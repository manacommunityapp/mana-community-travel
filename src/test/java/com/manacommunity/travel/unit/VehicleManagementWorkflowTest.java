package com.manacommunity.travel.unit;

import com.manacommunity.common.model.Community;
import com.manacommunity.common.user.model.AppUser;
import com.manacommunity.travel.vehicle.dto.RegisterVehicleRequest;
import com.manacommunity.travel.vehicle.entity.VehicleBlacklist;
import com.manacommunity.travel.vehicle.entity.VehicleRegistration;
import com.manacommunity.travel.vehicle.entity.VisitorVehiclePass;
import com.manacommunity.travel.vehicle.repository.VehicleBlacklistRepository;
import com.manacommunity.travel.vehicle.repository.VehicleRegistrationRepository;
import com.manacommunity.travel.vehicle.repository.VisitorVehiclePassRepository;
import com.manacommunity.travel.vehicle.service.VehicleBlacklistService;
import com.manacommunity.travel.vehicle.service.VehicleService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Vehicle and Gate Management Unit Tests")
class VehicleManagementWorkflowTest {

    @Mock
    private VehicleRegistrationRepository vehicleRepo;

    @Mock
    private VehicleBlacklistRepository blacklistRepo;

    @Mock
    private VisitorVehiclePassRepository visitorPassRepo;

    @InjectMocks
    private VehicleService vehicleService;

    @InjectMocks
    private VehicleBlacklistService blacklistService;

    private AppUser sampleResident;
    private Community sampleCommunity;

    @BeforeEach
    void setUp() {
        sampleCommunity = new Community();
        sampleCommunity.setId(10L);
        sampleCommunity.setName("Prestige Shantiniketan");

        sampleResident = AppUser.builder()
                .id(2001L)
                .fullName("Resident Rahul")
                .community(sampleCommunity)
                .build();
    }

    @Test
    @DisplayName("Resident registers a vehicle with normalized plate and active status")
    void testRegisterVehicle() {
        RegisterVehicleRequest req = new RegisterVehicleRequest();
        req.setPlateNumber("ka-01-ab-1234");
        req.setVehicleType("CAR");
        req.setMake("Toyota");
        req.setModel("Innova Hycross");
        req.setColor("Pearl White");

        when(vehicleRepo.save(any(VehicleRegistration.class))).thenAnswer(invocation -> {
            VehicleRegistration v = invocation.getArgument(0);
            v.setId(501L);
            return v;
        });

        VehicleRegistration registered = vehicleService.register(req, sampleResident);
        assertNotNull(registered);
        assertEquals(501L, registered.getId());
        assertEquals("KA-01-AB-1234", registered.getPlateNumber(), "Plate number must be upper-case and trimmed");
        assertEquals("ACTIVE", registered.getStatus());
        assertFalse(registered.getIsGateWhitelisted());
        assertEquals(sampleResident, registered.getOwner());
    }

    @Test
    @DisplayName("Resident toggles automated ANPR gate whitelisting")
    void testToggleGateWhitelist() {
        VehicleRegistration v = VehicleRegistration.builder()
                .id(501L)
                .owner(sampleResident)
                .plateNumber("KA-01-AB-1234")
                .status("ACTIVE")
                .isGateWhitelisted(false)
                .build();

        when(vehicleRepo.findById(501L)).thenReturn(Optional.of(v));
        when(vehicleRepo.save(any(VehicleRegistration.class))).thenAnswer(invocation -> invocation.getArgument(0));

        VehicleRegistration updated = vehicleService.toggleWhitelist(501L, true, sampleResident);
        assertTrue(updated.getIsGateWhitelisted());

        // Unauthorized caller check
        AppUser otherResident = AppUser.builder().id(9999L).build();
        assertThrows(RuntimeException.class, () -> vehicleService.toggleWhitelist(501L, false, otherResident));
    }

    @Test
    @DisplayName("Vehicle blacklist service adds, queries and clears blacklisted vehicles")
    void testBlacklistOperations() {
        when(blacklistRepo.save(any(VehicleBlacklist.class))).thenAnswer(invocation -> {
            VehicleBlacklist b = invocation.getArgument(0);
            b.setId(88L);
            return b;
        });

        VehicleBlacklist entry = blacklistService.addToBlacklist(10L, "dl-03-cc-9999", "Suspicious loitering", 2001L);
        assertNotNull(entry);
        assertEquals(88L, entry.getId());
        assertEquals("DL-03-CC-9999", entry.getPlateNumber());

        when(blacklistRepo.existsByCommunityIdAndPlateNumberAndIsActiveTrue(10L, "DL-03-CC-9999")).thenReturn(true);
        assertTrue(blacklistService.isBlacklisted(10L, "dl-03-cc-9999"));

        when(blacklistRepo.findById(88L)).thenReturn(Optional.of(entry));
        blacklistService.removeFromBlacklist(88L);
        assertFalse(entry.getIsActive());
    }
}
