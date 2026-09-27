package com.manacommunity.travel.service;

import com.manacommunity.travel.dto.CheckInRequest;
import com.manacommunity.travel.dto.CheckInStatusResponse;
import com.manacommunity.travel.dto.ParticipantResponse;
import com.manacommunity.travel.enums.CheckInType;
import com.manacommunity.travel.enums.ParticipantStatus;
import com.manacommunity.travel.model.TripCheckInLog;
import com.manacommunity.travel.model.TripParticipant;
import com.manacommunity.travel.repository.TripCheckInLogRepository;
import com.manacommunity.travel.repository.TripParticipantRepository;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class TripCheckInService {

    private final TripParticipantRepository participantRepository;
    private final TripCheckInLogRepository checkInLogRepository;

    // ─── QR GENERATION ───────────────────────────────────────────────────────

    public String generateQrCode(Long tripId, String boardingPassRef) {
        try {
            String qrPayload = String.format("MANA_TRIP:%d:%s", tripId, boardingPassRef);
            QRCodeWriter qrCodeWriter = new QRCodeWriter();
            BitMatrix bitMatrix = qrCodeWriter.encode(qrPayload, BarcodeFormat.QR_CODE, 300, 300);
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(bitMatrix, "PNG", outputStream);
            return Base64.getEncoder().encodeToString(outputStream.toByteArray());
        } catch (Exception e) {
            log.error("QR generation failed for boardingPassRef={}: {}", boardingPassRef, e.getMessage());
            return null;
        }
    }

    // ─── CHECK-IN SCAN ───────────────────────────────────────────────────────

    @Transactional
    public ParticipantResponse scanCheckIn(Long tripId, CheckInRequest req, Long scannedByUserId, Long communityId) {
        TripParticipant participant = participantRepository.findByBoardingPassRef(req.getBoardingPassRef())
                .filter(p -> p.getTripId().equals(tripId) && p.getCommunityId().equals(communityId))
                .orElseThrow(() -> new RuntimeException("Boarding pass not found: " + req.getBoardingPassRef()));

        // Prevent duplicate scan
        if (checkInLogRepository.existsByParticipantIdAndCheckInType(participant.getId(), req.getCheckInType())) {
            throw new RuntimeException("Already checked in for " + req.getCheckInType());
        }

        if (req.getCheckInType() == CheckInType.DEPARTURE_CHECKIN) {
            participant.setDepartureCheckedInAt(LocalDateTime.now());
            participant.setStatus(ParticipantStatus.CHECKED_IN);
        } else {
            participant.setReturnCheckedInAt(LocalDateTime.now());
            participant.setStatus(ParticipantStatus.RETURN_CHECKED_IN);
        }

        TripCheckInLog logEntry = TripCheckInLog.builder()
                .tripId(tripId)
                .participantId(participant.getId())
                .communityId(communityId)
                .checkInType(req.getCheckInType())
                .scannedByUserId(scannedByUserId)
                .build();

        checkInLogRepository.save(logEntry);
        TripParticipant saved = participantRepository.save(participant);
        log.info("CheckIn recorded: participantId={}, type={}", participant.getId(), req.getCheckInType().toString());

        // Build response via TripService mapper — lazy-load safe: use stub
        return buildParticipantResponse(saved);
    }

    // ─── STATUS DASHBOARD ────────────────────────────────────────────────────

    public CheckInStatusResponse getCheckInStatus(Long tripId, Long communityId) {
        List<TripParticipant> all = participantRepository.findByTripIdAndStatusIn(tripId, List.of(
                ParticipantStatus.CONFIRMED, ParticipantStatus.PAID, ParticipantStatus.CHECKED_IN,
                ParticipantStatus.RETURN_CHECKED_IN, ParticipantStatus.COMPLETED, ParticipantStatus.NO_SHOW));

        int total = all.size();
        int departureCheckedIn = (int) all.stream()
                .filter(p -> p.getDepartureCheckedInAt() != null).count();
        int returnCheckedIn = (int) all.stream()
                .filter(p -> p.getReturnCheckedInAt() != null).count();
        int notArrived = (int) all.stream()
                .filter(p -> p.getDepartureCheckedInAt() == null).count();
        int missing = (int) all.stream()
                .filter(p -> p.getDepartureCheckedInAt() != null && p.getReturnCheckedInAt() == null).count();

        return CheckInStatusResponse.builder()
                .tripId(tripId)
                .totalParticipants(total)
                .confirmedCount(total)
                .departureCheckedIn(departureCheckedIn)
                .notArrived(notArrived)
                .returnCheckedIn(returnCheckedIn)
                .missing(missing)
                .build();
    }

    // ─── INTERNAL HELPER ─────────────────────────────────────────────────────

    private ParticipantResponse buildParticipantResponse(TripParticipant p) {
        return ParticipantResponse.builder()
                .id(p.getId())
                .tripId(p.getTripId())
                .userId(p.getUserId())
                .userName(p.getUserName())
                .flatNumber(p.getFlatNumber())
                .tower(p.getTower())
                .status(p.getStatus())
                .boardingPassRef(p.getBoardingPassRef())
                .departureCheckedInAt(p.getDepartureCheckedInAt())
                .returnCheckedInAt(p.getReturnCheckedInAt())
                .joinedAt(p.getJoinedAt())
                .createdAt(p.getCreatedAt())
                .familyMembers(List.of())
                .build();
    }
}
