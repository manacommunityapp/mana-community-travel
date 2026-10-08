package com.manacommunity.travel.service;

import com.manacommunity.travel.dto.*;
import com.manacommunity.travel.enums.*;
import com.manacommunity.travel.model.*;
import com.manacommunity.travel.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TripService {

    private final TripRepository tripRepository;
    private final TripParticipantRepository participantRepository;
    private final TripFamilyMemberRepository familyMemberRepository;
    private final TripCheckInService checkInService;

    // ─── CREATE ──────────────────────────────────────────────────────────────

    @Transactional
    public TripResponse createTrip(CreateTripRequest req, Long organizerUserId,
                                   String organizerName, String organizerPhone, Long communityId) {
        Trip trip = Trip.builder()
                .communityId(communityId)
                .organizerUserId(organizerUserId)
                .organizerName(organizerName)
                .organizerPhone(organizerPhone)
                .title(req.getTitle())
                .tripType(req.getTripType())
                .description(req.getDescription())
                .origin(req.getOrigin())
                .destination(req.getDestination())
                .startDate(req.getStartDate())
                .endDate(req.getEndDate())
                .startTime(req.getStartTime())
                .returnTime(req.getReturnTime())
                .adultCapacity(req.getAdultCapacity() != null ? req.getAdultCapacity() : 0)
                .childCapacity(req.getChildCapacity() != null ? req.getChildCapacity() : 0)
                .joinMode(req.getJoinMode() != null ? req.getJoinMode() : JoinMode.ORGANIZER_APPROVAL)
                .pricingModel(req.getPricingModel() != null ? req.getPricingModel() : PricingModel.FREE)
                .adultPrice(req.getAdultPrice() != null ? req.getAdultPrice() : BigDecimal.ZERO)
                .childPrice(req.getChildPrice() != null ? req.getChildPrice() : BigDecimal.ZERO)
                .infantFree(req.getInfantFree() != null ? req.getInfantFree() : true)
                .refundPolicy7Days(req.getRefundPolicy7Days() != null ? req.getRefundPolicy7Days() : 100)
                .refundPolicy3to7Days(req.getRefundPolicy3to7Days() != null ? req.getRefundPolicy3to7Days() : 75)
                .refundPolicyUnder3Days(req.getRefundPolicyUnder3Days() != null ? req.getRefundPolicyUnder3Days() : 0)
                .coverImageUrl(req.getCoverImageUrl())
                .visibility(req.getVisibility())
                .emergencyContactName(req.getEmergencyContactName())
                .emergencyContactPhone(req.getEmergencyContactPhone())
                .emergencyNotes(req.getEmergencyNotes())
                .status(TripStatus.DRAFT)
                .build();

        // Add itinerary items
        if (req.getItinerary() != null) {
            for (ItineraryItemDto dto : req.getItinerary()) {
                TripItineraryItem item = TripItineraryItem.builder()
                        .trip(trip)
                        .time(dto.getTime())
                        .location(dto.getLocation())
                        .activity(dto.getActivity())
                        .durationMinutes(dto.getDurationMinutes())
                        .notes(dto.getNotes())
                        .sortOrder(dto.getSortOrder() != null ? dto.getSortOrder() : 0)
                        .build();
                trip.getItinerary().add(item);
            }
        }

        Trip saved = tripRepository.save(trip);
        log.info("Trip created: id={}, title={}", saved.getId(), saved.getTitle());
        return mapToResponse(saved);
    }

    // ─── PUBLISH ─────────────────────────────────────────────────────────────

    @Transactional
    public TripResponse publishTrip(Long tripId, Long organizerUserId, Long communityId) {
        Trip trip = tripRepository.findById(tripId)
                .filter(t -> t.getCommunityId().equals(communityId))
                .orElseThrow(() -> new RuntimeException("Trip not found: " + tripId));

        if (!trip.getOrganizerUserId().equals(organizerUserId)) {
            throw new RuntimeException("Only the organizer can publish this trip");
        }
        if (trip.getStatus() != TripStatus.DRAFT && trip.getStatus() != TripStatus.PENDING_APPROVAL) {
            throw new RuntimeException("Trip cannot be published from status: " + trip.getStatus());
        }

        trip.setStatus(TripStatus.REGISTRATION_OPEN);
        Trip saved = tripRepository.save(trip);
        log.info("Trip published: id={}", saved.getId());
        return mapToResponse(saved);
    }

    // ─── JOIN ────────────────────────────────────────────────────────────────

    @Transactional
    public ParticipantResponse joinTrip(Long tripId, JoinTripRequest req, Long userId,
                                        String userName, String phone, Long communityId) {
        // Pessimistic lock on trip row
        Trip trip = tripRepository.findByIdWithLock(tripId)
                .filter(t -> t.getCommunityId().equals(communityId))
                .orElseThrow(() -> new RuntimeException("Trip not found: " + tripId));

        if (trip.getStatus() != TripStatus.REGISTRATION_OPEN && trip.getStatus() != TripStatus.FULL) {
            throw new RuntimeException("Trip is not accepting registrations: " + trip.getStatus());
        }

        // Prevent duplicate join
        if (participantRepository.findByTripIdAndUserId(tripId, userId).isPresent()) {
            throw new RuntimeException("You have already joined this trip");
        }

        int requestedAdults = req.getAdultCount() != null ? req.getAdultCount() : 1;
        int requestedChildren = req.getChildCount() != null ? req.getChildCount() : 0;

        // Check capacity
        boolean capacityAvailable =
                (trip.getAdultCapacity() == 0 || trip.getCurrentAdultCount() + requestedAdults <= trip.getAdultCapacity()) &&
                (trip.getChildCapacity() == 0 || trip.getCurrentChildCount() + requestedChildren <= trip.getChildCapacity());

        ParticipantStatus initialStatus;
        Integer waitlistPos = null;

        if (!capacityAvailable) {
            // Add to waitlist
            int nextWaitPos = trip.getWaitlistCount() + 1;
            trip.setWaitlistCount(nextWaitPos);
            initialStatus = ParticipantStatus.WAITLISTED;
            waitlistPos = nextWaitPos;
        } else if (trip.getJoinMode() == JoinMode.INSTANT_JOIN) {
            // Increment capacity counters
            trip.setCurrentAdultCount(trip.getCurrentAdultCount() + requestedAdults);
            trip.setCurrentChildCount(trip.getCurrentChildCount() + requestedChildren);
            trip.setCurrentParticipantFamilies(trip.getCurrentParticipantFamilies() + 1);
            initialStatus = ParticipantStatus.CONFIRMED;
            // Flip to FULL if at capacity
            if (trip.getAdultCapacity() > 0 && trip.getCurrentAdultCount() >= trip.getAdultCapacity()) {
                trip.setStatus(TripStatus.FULL);
            }
        } else {
            initialStatus = ParticipantStatus.REQUESTED;
        }

        String boardingPassRef = null;
        String qrCode = null;
        if (initialStatus == ParticipantStatus.CONFIRMED) {
            boardingPassRef = "TP-" + tripId + "-" + (req.getFlatNumber() != null ? req.getFlatNumber() : userId);
            qrCode = checkInService.generateQrCode(tripId, boardingPassRef);
        }

        TripParticipant participant = TripParticipant.builder()
                .tripId(tripId)
                .communityId(communityId)
                .userId(userId)
                .userName(userName)
                .flatNumber(req.getFlatNumber())
                .tower(req.getTower())
                .contactPhone(req.getContactPhone() != null ? req.getContactPhone() : phone)
                .adultCount(requestedAdults)
                .childCount(requestedChildren)
                .status(initialStatus)
                .boardingPassRef(boardingPassRef)
                .boardingPassQrCodeBase64(qrCode)
                .waitlistPosition(waitlistPos)
                .joinedAt(initialStatus == ParticipantStatus.CONFIRMED ? LocalDateTime.now() : null)
                .build();

        // Add family members
        if (req.getFamilyMembers() != null) {
            for (MemberDto m : req.getFamilyMembers()) {
                TripFamilyMember fm = TripFamilyMember.builder()
                        .participant(participant)
                        .name(m.getName())
                        .memberType(m.getMemberType())
                        .ageGroup(m.getAgeGroup())
                        .build();
                participant.getFamilyMembers().add(fm);
            }
        }

        tripRepository.save(trip);
        TripParticipant saved = participantRepository.save(participant);
        log.info("Participant joined trip: tripId={}, userId={}, status={}", tripId, userId, initialStatus.toString());
        return mapParticipant(saved);
    }

    // ─── APPROVE / REJECT ────────────────────────────────────────────────────

    @Transactional
    public ParticipantResponse approveOrReject(Long tripId, Long participantId, TripApprovalRequest req,
                                               Long organizerUserId, Long communityId) {
        Trip trip = tripRepository.findByIdWithLock(tripId)
                .filter(t -> t.getCommunityId().equals(communityId))
                .orElseThrow(() -> new RuntimeException("Trip not found: " + tripId));

        if (!trip.getOrganizerUserId().equals(organizerUserId)) {
            throw new RuntimeException("Only the organizer can approve/reject participants");
        }

        TripParticipant participant = participantRepository.findById(participantId)
                .filter(p -> p.getTripId().equals(tripId))
                .orElseThrow(() -> new RuntimeException("Participant not found: " + participantId));

        if (participant.getStatus() != ParticipantStatus.REQUESTED) {
            throw new RuntimeException("Participant is not in REQUESTED state: " + participant.getStatus());
        }

        if (Boolean.TRUE.equals(req.getApprove())) {
            int requestedAdults = participant.getAdultCount();
            int requestedChildren = participant.getChildCount();
            boolean capacityAvailable =
                    (trip.getAdultCapacity() == 0 || trip.getCurrentAdultCount() + requestedAdults <= trip.getAdultCapacity());

            if (!capacityAvailable) {
                throw new RuntimeException("No capacity available to approve this participant");
            }

            trip.setCurrentAdultCount(trip.getCurrentAdultCount() + requestedAdults);
            trip.setCurrentChildCount(trip.getCurrentChildCount() + requestedChildren);
            trip.setCurrentParticipantFamilies(trip.getCurrentParticipantFamilies() + 1);

            if (trip.getAdultCapacity() > 0 && trip.getCurrentAdultCount() >= trip.getAdultCapacity()) {
                trip.setStatus(TripStatus.FULL);
            }

            String boardingPassRef = "TP-" + tripId + "-" + (participant.getFlatNumber() != null ?
                    participant.getFlatNumber() : participant.getUserId());
            String qrCode = checkInService.generateQrCode(tripId, boardingPassRef);

            participant.setStatus(ParticipantStatus.CONFIRMED);
            participant.setBoardingPassRef(boardingPassRef);
            participant.setBoardingPassQrCodeBase64(qrCode);
            participant.setJoinedAt(LocalDateTime.now());
        } else {
            participant.setStatus(ParticipantStatus.REJECTED);
            participant.setCancelledAt(LocalDateTime.now());
            participant.setCancellationReason(req.getMessage());
        }

        tripRepository.save(trip);
        TripParticipant saved = participantRepository.save(participant);
        log.info("Participant approval decision: participantId={}, approved={}", participantId, req.getApprove().toString());
        return mapParticipant(saved);
    }

    // ─── LEAVE / CANCEL ──────────────────────────────────────────────────────

    @Transactional
    public ParticipantResponse leaveTrip(Long tripId, Long userId, String reason, Long communityId) {
        Trip trip = tripRepository.findByIdWithLock(tripId)
                .filter(t -> t.getCommunityId().equals(communityId))
                .orElseThrow(() -> new RuntimeException("Trip not found: " + tripId));

        TripParticipant participant = participantRepository.findByTripIdAndUserId(tripId, userId)
                .orElseThrow(() -> new RuntimeException("Participant not found for user: " + userId));

        if (participant.getStatus() == ParticipantStatus.CANCELLED ||
                participant.getStatus() == ParticipantStatus.COMPLETED) {
            throw new RuntimeException("Cannot cancel from status: " + participant.getStatus());
        }

        boolean wasConfirmed = participant.getStatus() == ParticipantStatus.CONFIRMED
                || participant.getStatus() == ParticipantStatus.PAID
                || participant.getStatus() == ParticipantStatus.PAYMENT_PENDING;

        // Calculate refund
        BigDecimal refundAmount = BigDecimal.ZERO;
        if (wasConfirmed && participant.getAmountPaid() != null) {
            int refundPct = calculateRefundPercentage(trip, participant);
            refundAmount = participant.getAmountPaid()
                    .multiply(BigDecimal.valueOf(refundPct))
                    .divide(BigDecimal.valueOf(100));
        }

        participant.setStatus(ParticipantStatus.CANCELLED);
        participant.setCancelledAt(LocalDateTime.now());
        participant.setCancellationReason(reason);
        participant.setRefundAmount(refundAmount);

        if (wasConfirmed) {
            trip.setCurrentAdultCount(Math.max(0, trip.getCurrentAdultCount() - participant.getAdultCount()));
            trip.setCurrentChildCount(Math.max(0, trip.getCurrentChildCount() - participant.getChildCount()));
            trip.setCurrentParticipantFamilies(Math.max(0, trip.getCurrentParticipantFamilies() - 1));

            // Reopen if was FULL
            if (trip.getStatus() == TripStatus.FULL) {
                trip.setStatus(TripStatus.REGISTRATION_OPEN);
            }

            // Auto-promote first waitlisted
            participantRepository.findFirstByTripIdAndStatusOrderByWaitlistPositionAsc(tripId, ParticipantStatus.WAITLISTED)
                    .ifPresent(waitlisted -> {
                        waitlisted.setStatus(ParticipantStatus.PAYMENT_PENDING);
                        waitlisted.setWaitlistPosition(null);
                        trip.setWaitlistCount(Math.max(0, trip.getWaitlistCount() - 1));
                        participantRepository.save(waitlisted);
                        log.info("Promoted waitlisted participant: id={}", waitlisted.getId());
                    });
        }

        tripRepository.save(trip);
        TripParticipant saved = participantRepository.save(participant);
        log.info("Participant left trip: tripId={}, userId={}", tripId, userId);
        return mapParticipant(saved);
    }

    // ─── GET TRIPS ───────────────────────────────────────────────────────────

    public Page<TripSummaryResponse> getTrips(Long communityId, Pageable pageable) {
        List<TripStatus> visibleStatuses = List.of(
                TripStatus.REGISTRATION_OPEN, TripStatus.REGISTRATION_CLOSED,
                TripStatus.FULL, TripStatus.IN_PROGRESS, TripStatus.PUBLISHED);
        return tripRepository.findByCommunityIdAndStatusIn(communityId, visibleStatuses, pageable)
                .map(this::mapToSummary);
    }

    public TripResponse getTripById(Long tripId, Long communityId) {
        Trip trip = tripRepository.findById(tripId)
                .filter(t -> t.getCommunityId().equals(communityId))
                .orElseThrow(() -> new RuntimeException("Trip not found: " + tripId));
        return mapToResponse(trip);
    }

    public List<TripSummaryResponse> getMyOrganizedTrips(Long organizerUserId, Long communityId) {
        return tripRepository.findByOrganizerUserIdAndCommunityId(organizerUserId, communityId)
                .stream().map(this::mapToSummary).collect(Collectors.toList());
    }

    // ─── UPDATE ──────────────────────────────────────────────────────────────

    @Transactional
    public TripResponse updateTrip(Long tripId, CreateTripRequest req, Long organizerUserId, Long communityId) {
        Trip trip = tripRepository.findById(tripId)
                .filter(t -> t.getCommunityId().equals(communityId))
                .orElseThrow(() -> new RuntimeException("Trip not found: " + tripId));

        if (!trip.getOrganizerUserId().equals(organizerUserId)) {
            throw new RuntimeException("Only the organizer can update this trip");
        }
        if (trip.getStatus() != TripStatus.DRAFT && trip.getStatus() != TripStatus.PENDING_APPROVAL) {
            throw new RuntimeException("Cannot update trip in status: " + trip.getStatus());
        }

        trip.setTitle(req.getTitle());
        trip.setDescription(req.getDescription());
        trip.setOrigin(req.getOrigin());
        trip.setDestination(req.getDestination());
        trip.setStartDate(req.getStartDate());
        trip.setEndDate(req.getEndDate());
        trip.setStartTime(req.getStartTime());
        trip.setReturnTime(req.getReturnTime());
        if (req.getAdultCapacity() != null) trip.setAdultCapacity(req.getAdultCapacity());
        if (req.getChildCapacity() != null) trip.setChildCapacity(req.getChildCapacity());
        if (req.getJoinMode() != null) trip.setJoinMode(req.getJoinMode());
        if (req.getPricingModel() != null) trip.setPricingModel(req.getPricingModel());
        if (req.getAdultPrice() != null) trip.setAdultPrice(req.getAdultPrice());
        if (req.getChildPrice() != null) trip.setChildPrice(req.getChildPrice());
        if (req.getInfantFree() != null) trip.setInfantFree(req.getInfantFree());
        if (req.getCoverImageUrl() != null) trip.setCoverImageUrl(req.getCoverImageUrl());
        if (req.getVisibility() != null) trip.setVisibility(req.getVisibility());
        if (req.getEmergencyContactName() != null) trip.setEmergencyContactName(req.getEmergencyContactName());
        if (req.getEmergencyContactPhone() != null) trip.setEmergencyContactPhone(req.getEmergencyContactPhone());
        if (req.getEmergencyNotes() != null) trip.setEmergencyNotes(req.getEmergencyNotes());

        return mapToResponse(tripRepository.save(trip));
    }

    // ─── CANCEL TRIP ─────────────────────────────────────────────────────────

    @Transactional
    public TripResponse cancelTrip(Long tripId, Long organizerUserId, Long communityId) {
        Trip trip = tripRepository.findById(tripId)
                .filter(t -> t.getCommunityId().equals(communityId))
                .orElseThrow(() -> new RuntimeException("Trip not found: " + tripId));

        if (!trip.getOrganizerUserId().equals(organizerUserId)) {
            throw new RuntimeException("Only the organizer can cancel this trip");
        }
        if (trip.getStatus() == TripStatus.COMPLETED || trip.getStatus() == TripStatus.CANCELLED) {
            throw new RuntimeException("Trip is already in final state: " + trip.getStatus());
        }

        trip.setStatus(TripStatus.CANCELLED);
        // Mark all non-cancelled participants as cancelled
        List<TripParticipant> participants = participantRepository.findByTripId(tripId);
        for (TripParticipant p : participants) {
            if (p.getStatus() != ParticipantStatus.CANCELLED && p.getStatus() != ParticipantStatus.REJECTED) {
                p.setStatus(ParticipantStatus.CANCELLED);
                p.setCancelledAt(LocalDateTime.now());
                p.setCancellationReason("Trip cancelled by organizer");
                if (p.getAmountPaid() != null) {
                    p.setRefundAmount(p.getAmountPaid()); // full refund on organizer cancel
                }
            }
        }
        participantRepository.saveAll(participants);

        return mapToResponse(tripRepository.save(trip));
    }

    // ─── HELPERS ─────────────────────────────────────────────────────────────

    private int calculateRefundPercentage(Trip trip, TripParticipant participant) {
        long daysUntilTrip = ChronoUnit.DAYS.between(LocalDateTime.now().toLocalDate(), trip.getStartDate());
        if (daysUntilTrip >= 7) return trip.getRefundPolicy7Days();
        if (daysUntilTrip >= 3) return trip.getRefundPolicy3to7Days();
        return trip.getRefundPolicyUnder3Days();
    }

    public TripResponse mapToResponse(Trip trip) {
        return TripResponse.builder()
                .id(trip.getId())
                .communityId(trip.getCommunityId())
                .organizerUserId(trip.getOrganizerUserId())
                .organizerName(trip.getOrganizerName())
                .organizerPhone(trip.getOrganizerPhone())
                .title(trip.getTitle())
                .tripType(trip.getTripType())
                .description(trip.getDescription())
                .origin(trip.getOrigin())
                .destination(trip.getDestination())
                .startDate(trip.getStartDate())
                .endDate(trip.getEndDate())
                .startTime(trip.getStartTime())
                .returnTime(trip.getReturnTime())
                .adultCapacity(trip.getAdultCapacity())
                .childCapacity(trip.getChildCapacity())
                .currentAdultCount(trip.getCurrentAdultCount())
                .currentChildCount(trip.getCurrentChildCount())
                .currentParticipantFamilies(trip.getCurrentParticipantFamilies())
                .waitlistCount(trip.getWaitlistCount())
                .joinMode(trip.getJoinMode())
                .pricingModel(trip.getPricingModel())
                .adultPrice(trip.getAdultPrice())
                .childPrice(trip.getChildPrice())
                .infantFree(trip.getInfantFree())
                .refundPolicy7Days(trip.getRefundPolicy7Days())
                .refundPolicy3to7Days(trip.getRefundPolicy3to7Days())
                .refundPolicyUnder3Days(trip.getRefundPolicyUnder3Days())
                .status(trip.getStatus())
                .coverImageUrl(trip.getCoverImageUrl())
                .visibility(trip.getVisibility())
                .emergencyContactName(trip.getEmergencyContactName())
                .emergencyContactPhone(trip.getEmergencyContactPhone())
                .emergencyNotes(trip.getEmergencyNotes())
                .itinerary(trip.getItinerary().stream().map(i -> {
                    ItineraryItemDto d = new ItineraryItemDto();
                    d.setTime(i.getTime());
                    d.setLocation(i.getLocation());
                    d.setActivity(i.getActivity());
                    d.setDurationMinutes(i.getDurationMinutes());
                    d.setNotes(i.getNotes());
                    d.setSortOrder(i.getSortOrder());
                    return d;
                }).collect(Collectors.toList()))
                .transports(trip.getTransports().stream().map(t -> TransportDto.builder()
                        .id(t.getId())
                        .vehicleType(t.getVehicleType())
                        .totalSeats(t.getTotalSeats())
                        .occupiedSeats(t.getOccupiedSeats())
                        .driverName(t.getDriverName())
                        .driverPhone(t.getDriverPhone())
                        .pickupLocation(t.getPickupLocation())
                        .pickupTime(t.getPickupTime())
                        .providerName(t.getProviderName())
                        .vehicleNumber(t.getVehicleNumber())
                        .notes(t.getNotes())
                        .build()).collect(Collectors.toList()))
                .costBreakdowns(trip.getCostBreakdowns().stream().map(c -> CostBreakdownDto.builder()
                        .id(c.getId())
                        .category(c.getCategory())
                        .amount(c.getAmount())
                        .notes(c.getNotes())
                        .build()).collect(Collectors.toList()))
                .createdAt(trip.getCreatedAt())
                .updatedAt(trip.getUpdatedAt())
                .build();
    }

    public TripSummaryResponse mapToSummary(Trip trip) {
        return TripSummaryResponse.builder()
                .id(trip.getId())
                .title(trip.getTitle())
                .tripType(trip.getTripType())
                .destination(trip.getDestination())
                .startDate(trip.getStartDate())
                .endDate(trip.getEndDate())
                .currentParticipantFamilies(trip.getCurrentParticipantFamilies())
                .adultCapacity(trip.getAdultCapacity())
                .adultPrice(trip.getAdultPrice())
                .status(trip.getStatus())
                .coverImageUrl(trip.getCoverImageUrl())
                .organizerName(trip.getOrganizerName())
                .build();
    }

    public ParticipantResponse mapParticipant(TripParticipant p) {
        return ParticipantResponse.builder()
                .id(p.getId())
                .tripId(p.getTripId())
                .userId(p.getUserId())
                .userName(p.getUserName())
                .flatNumber(p.getFlatNumber())
                .tower(p.getTower())
                .contactPhone(p.getContactPhone())
                .adultCount(p.getAdultCount())
                .childCount(p.getChildCount())
                .status(p.getStatus())
                .boardingPassRef(p.getBoardingPassRef())
                .boardingPassQrCodeBase64(p.getBoardingPassQrCodeBase64())
                .departureCheckedInAt(p.getDepartureCheckedInAt())
                .returnCheckedInAt(p.getReturnCheckedInAt())
                .waitlistPosition(p.getWaitlistPosition())
                .paidAt(p.getPaidAt())
                .paymentTransactionId(p.getPaymentTransactionId())
                .amountPaid(p.getAmountPaid())
                .refundAmount(p.getRefundAmount())
                .joinedAt(p.getJoinedAt())
                .cancelledAt(p.getCancelledAt())
                .cancellationReason(p.getCancellationReason())
                .familyMembers(p.getFamilyMembers().stream().map(fm -> FamilyMemberResponse.builder()
                        .id(fm.getId())
                        .name(fm.getName())
                        .memberType(fm.getMemberType())
                        .ageGroup(fm.getAgeGroup())
                        .boardingPassRef(fm.getBoardingPassRef())
                        .build()).collect(Collectors.toList()))
                .createdAt(p.getCreatedAt())
                .build();
    }
}
