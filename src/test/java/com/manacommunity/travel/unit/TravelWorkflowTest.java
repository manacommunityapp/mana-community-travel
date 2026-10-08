package com.manacommunity.travel.unit;

import com.manacommunity.travel.dto.*;
import com.manacommunity.travel.enums.*;
import com.manacommunity.travel.model.*;
import com.manacommunity.travel.repository.*;
import com.manacommunity.travel.service.TripCheckInService;
import com.manacommunity.travel.service.TripService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Mana Community Travel End-to-End Workflow Unit Tests")
class TravelWorkflowTest {

    @Mock
    private TripRepository tripRepository;

    @Mock
    private TripParticipantRepository participantRepository;

    @Mock
    private TripFamilyMemberRepository familyMemberRepository;

    @Mock
    private TripCheckInService checkInService;

    @InjectMocks
    private TripService tripService;

    private Trip sampleTrip;

    @BeforeEach
    void setUp() {
        sampleTrip = Trip.builder()
                .id(101L)
                .communityId(1L)
                .organizerUserId(501L)
                .organizerName("Sandeep Organiser")
                .organizerPhone("9999999999")
                .title("Goa Community Weekend Getaway")
                .tripType(TripType.WEEKEND_TRIP)
                .origin("Bangalore")
                .destination("Goa")
                .startDate(LocalDate.now().plusDays(10))
                .endDate(LocalDate.now().plusDays(13))
                .adultCapacity(2)
                .childCapacity(2)
                .currentAdultCount(0)
                .currentChildCount(0)
                .currentParticipantFamilies(0)
                .waitlistCount(0)
                .joinMode(JoinMode.INSTANT_JOIN)
                .pricingModel(PricingModel.PER_PERSON)
                .adultPrice(BigDecimal.valueOf(5000))
                .childPrice(BigDecimal.valueOf(2500))
                .refundPolicy7Days(100)
                .refundPolicy3to7Days(75)
                .refundPolicyUnder3Days(0)
                .status(TripStatus.REGISTRATION_OPEN)
                .itinerary(new ArrayList<>())
                .transports(new ArrayList<>())
                .costBreakdowns(new ArrayList<>())
                .build();
    }

    @Test
    @DisplayName("End-to-End Travel Lifecycle: Trip Join -> QR Pass -> Capacity Full -> Waitlist -> Cancellation and Refund -> Waitlist Auto-Promotion")
    void testTravelLifecycleWithWaitlistAndRefund() {
        // 1. Participant 1 joins (1 adult) - takes 1st capacity spot
        when(tripRepository.findByIdWithLock(101L)).thenReturn(Optional.of(sampleTrip));
        when(participantRepository.findByTripIdAndUserId(101L, 1001L)).thenReturn(Optional.empty());
        when(checkInService.generateQrCode(any(), any())).thenReturn("BASE64_QR_CODE");
        when(participantRepository.save(any(TripParticipant.class))).thenAnswer(i -> {
            TripParticipant p = i.getArgument(0);
            p.setId(201L);
            return p;
        });

        JoinTripRequest joinReq1 = new JoinTripRequest();
        joinReq1.setAdultCount(1);
        joinReq1.setChildCount(0);
        joinReq1.setFlatNumber("A-101");
        joinReq1.setTower("Tower A");

        ParticipantResponse p1Resp = tripService.joinTrip(101L, joinReq1, 1001L, "Alice", "9876543210", 1L);
        assertNotNull(p1Resp);
        assertEquals(ParticipantStatus.CONFIRMED, p1Resp.getStatus());
        assertEquals("BASE64_QR_CODE", p1Resp.getBoardingPassQrCodeBase64());
        assertEquals(1, sampleTrip.getCurrentAdultCount());

        // 2. Participant 2 joins (1 adult) - fills capacity (2/2) -> flips to FULL
        when(participantRepository.findByTripIdAndUserId(101L, 1002L)).thenReturn(Optional.empty());
        JoinTripRequest joinReq2 = new JoinTripRequest();
        joinReq2.setAdultCount(1);
        joinReq2.setChildCount(0);
        joinReq2.setFlatNumber("B-202");

        ParticipantResponse p2Resp = tripService.joinTrip(101L, joinReq2, 1002L, "Bob", "9876543211", 1L);
        assertEquals(ParticipantStatus.CONFIRMED, p2Resp.getStatus());
        assertEquals(2, sampleTrip.getCurrentAdultCount());
        assertEquals(TripStatus.FULL, sampleTrip.getStatus());

        // 3. Participant 3 attempts to join -> Exceeds capacity -> Auto-placed on WAITLIST (position 1)
        when(participantRepository.findByTripIdAndUserId(101L, 1003L)).thenReturn(Optional.empty());
        JoinTripRequest joinReq3 = new JoinTripRequest();
        joinReq3.setAdultCount(1);
        joinReq3.setChildCount(0);
        joinReq3.setFlatNumber("C-303");

        ParticipantResponse p3Resp = tripService.joinTrip(101L, joinReq3, 1003L, "Charlie", "9876543212", 1L);
        assertEquals(ParticipantStatus.WAITLISTED, p3Resp.getStatus());
        assertEquals(1, p3Resp.getWaitlistPosition());
        assertEquals(1, sampleTrip.getWaitlistCount());

        // 4. Participant 1 cancels 10 days before trip -> 100% refund calculated -> Waitlisted Participant 3 auto-promoted
        TripParticipant p1 = TripParticipant.builder()
                .id(201L)
                .tripId(101L)
                .userId(1001L)
                .communityId(1L)
                .status(ParticipantStatus.CONFIRMED)
                .adultCount(1)
                .childCount(0)
                .amountPaid(BigDecimal.valueOf(5000))
                .build();

        TripParticipant waitlistedP3 = TripParticipant.builder()
                .id(203L)
                .tripId(101L)
                .userId(1003L)
                .communityId(1L)
                .status(ParticipantStatus.WAITLISTED)
                .waitlistPosition(1)
                .adultCount(1)
                .childCount(0)
                .build();

        when(participantRepository.findByTripIdAndUserId(101L, 1001L)).thenReturn(Optional.of(p1));
        when(participantRepository.findFirstByTripIdAndStatusOrderByWaitlistPositionAsc(101L, ParticipantStatus.WAITLISTED))
                .thenReturn(Optional.of(waitlistedP3));

        ParticipantResponse cancelResp = tripService.leaveTrip(101L, 1001L, "Personal emergency", 1L);
        assertEquals(ParticipantStatus.CANCELLED, cancelResp.getStatus());
        assertEquals(BigDecimal.valueOf(5000), cancelResp.getRefundAmount());

        // Verify waitlisted participant promoted to PAYMENT_PENDING
        assertEquals(ParticipantStatus.PAYMENT_PENDING, waitlistedP3.getStatus());
        assertNull(waitlistedP3.getWaitlistPosition());
        verify(participantRepository, times(1)).save(waitlistedP3);
    }
}
