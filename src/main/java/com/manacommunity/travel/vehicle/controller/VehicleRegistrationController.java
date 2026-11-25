package com.manacommunity.travel.vehicle.controller;

import com.manacommunity.common.user.model.AppUser;
import com.manacommunity.common.user.security.UserPrincipal;
import com.manacommunity.travel.service.LoggedInUserService;
import com.manacommunity.travel.vehicle.dto.RegisterVehicleRequest;
import com.manacommunity.travel.vehicle.entity.VehicleRegistration;
import com.manacommunity.travel.vehicle.service.VehicleService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vehicles")
@RequiredArgsConstructor
public class VehicleRegistrationController {

    private final VehicleService vehicleService;
    private final LoggedInUserService loggedInUserService;

    @GetMapping
    public ResponseEntity<List<VehicleRegistration>> getMyVehicles(@AuthenticationPrincipal UserPrincipal principal) {
        AppUser caller = loggedInUserService.resolve(principal);
        return ResponseEntity.ok(vehicleService.getMyVehicles(caller));
    }

    @PostMapping
    public ResponseEntity<VehicleRegistration> registerVehicle(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestBody RegisterVehicleRequest request) {
        AppUser caller = loggedInUserService.resolve(principal);
        VehicleRegistration vehicle = vehicleService.register(request, caller);
        return ResponseEntity.status(HttpStatus.CREATED).body(vehicle);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteVehicle(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long id) {
        AppUser caller = loggedInUserService.resolve(principal);
        vehicleService.remove(id, caller);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/whitelist")
    public ResponseEntity<VehicleRegistration> toggleWhitelist(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long id,
            @RequestBody ToggleWhitelistRequest req) {
        AppUser caller = loggedInUserService.resolve(principal);
        return ResponseEntity.ok(vehicleService.toggleWhitelist(id, req.isEnabled(), caller));
    }

    @Data
    public static class ToggleWhitelistRequest {
        private boolean enabled;
    }
}
