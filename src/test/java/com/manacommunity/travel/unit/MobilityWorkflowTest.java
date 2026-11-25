package com.manacommunity.travel.unit;

import com.manacommunity.common.model.Community;
import com.manacommunity.common.user.model.AppUser;
import com.manacommunity.travel.mobility.dto.FareQuoteRequest;
import com.manacommunity.travel.mobility.dto.MobilityFareQuoteDto;
import com.manacommunity.travel.mobility.engine.CommuteMatchingEngine;
import com.manacommunity.travel.mobility.model.MobilityServiceType;
import com.manacommunity.travel.mobility.repository.*;
import com.manacommunity.travel.mobility.service.MobilityDriverLocationCacheService;
import com.manacommunity.travel.mobility.service.impl.MobilityServiceImpl;
import com.manacommunity.travel.repository.CommunityRepository;
import com.manacommunity.travel.service.ExpoPushService;
import com.manacommunity.travel.storage.FileStorageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Mobility Subsystem Unit and Workflow Tests")
class MobilityWorkflowTest {

    @Mock
    private MobilityTripRepository tripRepo;
    @Mock
    private MobilityDriverRepository driverRepo;
    @Mock
    private MobilityDriverDocumentRepository docRepo;
    @Mock
    private MobilityVehicleRepository vehicleRepo;
    @Mock
    private MobilityDriverOfferRepository driverOfferRepo;
    @Mock
    private MobilityCarpoolOfferRepository carpoolOfferRepo;
    @Mock
    private MobilityCarpoolBookingRepository carpoolBookingRepo;
    @Mock
    private MobilityJourneySlotRepository journeySlotRepo;
    @Mock
    private MobilityJourneyMatchRepository matchRepo;
    @Mock
    private MobilityAirportRideRequestRepository airportRideRequestRepo;
    @Mock
    private MobilityServiceZoneRepository zoneRepo;
    @Mock
    private CommunityRepository communityRepo;
    @Mock
    private CommuteMatchingEngine matchingEngine;
    @Mock
    private ExpoPushService expoPushService;
    @Mock
    private FileStorageService fileStorageService;

    private CommuteMatchingEngine realMatchingEngine;
    private MobilityDriverLocationCacheService locationCacheService;

    private AppUser sampleUser;
    private Community sampleCommunity;

    @BeforeEach
    void setUp() {
        realMatchingEngine = new CommuteMatchingEngine();
        locationCacheService = new MobilityDriverLocationCacheService(null);

        sampleCommunity = new Community();
        sampleCommunity.setId(1L);
        sampleCommunity.setName("Palm Meadows");

        sampleUser = AppUser.builder()
                .id(1001L)
                .fullName("John Doe")
                .phone("+919876543210")
                .community(sampleCommunity)
                .build();
    }

    @Test
    @DisplayName("CommuteMatchingEngine calculates accurate Haversine distance in kilometers")
    void testCommuteDistanceCalculation() {
        // Bangalore MG Road to Kempegowda International Airport (~27-30 km straight line)
        double lat1 = 12.9716;
        double lon1 = 77.5946;
        double lat2 = 13.1986;
        double lon2 = 77.7066;

        double distance = realMatchingEngine.calculateDistanceKm(lat1, lon1, lat2, lon2);
        assertTrue(distance > 25.0 && distance < 35.0, "Distance should be between 25 and 35 km");

        // Zero distance when same coordinates
        assertEquals(0.0, realMatchingEngine.calculateDistanceKm(lat1, lon1, lat1, lon1));
        // Null safety
        assertEquals(0.0, realMatchingEngine.calculateDistanceKm(null, null, lat2, lon2));
    }

    @Test
    @DisplayName("CommuteMatchingEngine correctly evaluates route detour tolerance")
    void testRouteCompatibility() {
        // Route 1: Pickup and drop within 2 km of driver route -> Compatible
        boolean compatible = realMatchingEngine.isRouteCompatible(
                12.9716, 77.5946, 13.1986, 77.7066,
                12.9750, 77.5980, 13.1950, 77.7040,
                3.5
        );
        assertTrue(compatible, "Nearby pickup and drop should be route-compatible");

        // Route 2: Detour exceeding 3.5 km
        boolean incompatible = realMatchingEngine.isRouteCompatible(
                12.9716, 77.5946, 13.1986, 77.7066,
                12.8500, 77.5000, 13.1986, 77.7066,
                3.5
        );
        assertFalse(incompatible, "Detour > 3.5km should not be compatible");
    }

    @Test
    @DisplayName("CommuteMatchingEngine enforces gender safety for ladies-only rides")
    void testLadiesOnlyRideRule() {
        assertTrue(realMatchingEngine.canRiderBook(false, "MALE"));
        assertTrue(realMatchingEngine.canRiderBook(false, "FEMALE"));
        assertTrue(realMatchingEngine.canRiderBook(true, "FEMALE"));
        assertFalse(realMatchingEngine.canRiderBook(true, "MALE"));
        assertFalse(realMatchingEngine.canRiderBook(true, "OTHER"));
    }

    @Test
    @DisplayName("Driver location cache returns false when redis is null for database fallback")
    void testDriverLocationCacheFallback() {
        MobilityDriverLocationCacheService cacheService = new MobilityDriverLocationCacheService(null);
        boolean cached = cacheService.updateLocation(55L, 12.9716, 77.5946, true);
        assertFalse(cached, "When redis template is null, updateLocation returns false for database fallback");
        assertTrue(cacheService.drainDirtyLocations().isEmpty());
    }

    @Test
    @DisplayName("Driver location in-memory cache records and drains dirty locations when redis is available")
    @SuppressWarnings("unchecked")
    void testDriverLocationCacheWithRedis() {
        org.springframework.data.redis.core.StringRedisTemplate mockRedis = mock(org.springframework.data.redis.core.StringRedisTemplate.class);
        org.springframework.data.redis.core.HashOperations hashOps = mock(org.springframework.data.redis.core.HashOperations.class);
        org.springframework.data.redis.core.GeoOperations geoOps = mock(org.springframework.data.redis.core.GeoOperations.class);
        when(mockRedis.opsForHash()).thenReturn(hashOps);
        when(mockRedis.opsForGeo()).thenReturn(geoOps);

        MobilityDriverLocationCacheService cacheService = new MobilityDriverLocationCacheService(mockRedis);
        boolean cached = cacheService.updateLocation(55L, 12.9716, 77.5946, true);
        assertTrue(cached, "With redis template, redis caching succeeds");

        var dirty = cacheService.drainDirtyLocations();
        assertTrue(dirty.containsKey(55L), "Dirty map should record driver 55");
        assertEquals(12.9716, dirty.get(55L).lat());
        assertEquals(77.5946, dirty.get(55L).lng());

        // Second drain should be empty
        assertTrue(cacheService.drainDirtyLocations().isEmpty());
    }

    @Test
    @DisplayName("MobilityService creates fare quote with tax and total calculation")
    void testFareQuote() {
        MobilityServiceImpl service = new MobilityServiceImpl(
                tripRepo, driverRepo, docRepo, vehicleRepo, driverOfferRepo,
                carpoolOfferRepo, carpoolBookingRepo, journeySlotRepo, matchRepo,
                airportRideRequestRepo, zoneRepo, communityRepo, realMatchingEngine,
                expoPushService, fileStorageService
        );

        FareQuoteRequest req = new FareQuoteRequest();
        req.setPickupLat(12.9716);
        req.setPickupLng(77.5946);
        req.setDestLat(13.1986);
        req.setDestLng(77.7066);
        req.setServiceType(MobilityServiceType.CAB);

        MobilityFareQuoteDto quote = service.getFareQuote(sampleUser, req);
        assertNotNull(quote);
        assertTrue(quote.getDistanceKm() > 20.0);
        assertNotNull(quote.getBaseFare());
        assertNotNull(quote.getTotal());
        assertTrue(quote.getTotal().compareTo(BigDecimal.ZERO) > 0);
        assertTrue(quote.getExpiresAt() > System.currentTimeMillis());
    }
}
