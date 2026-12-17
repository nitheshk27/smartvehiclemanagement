package com.vehicle.controller;

import com.vehicle.dto.VehicleRequest;
import com.vehicle.dto.VehicleResponse;
import com.vehicle.model.User;
import com.vehicle.service.AuthService;
import com.vehicle.service.VehicleService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/vehicles")
public class VehicleController {

    private final VehicleService vehicleService;
    private final AuthService authService;

    public VehicleController(VehicleService vehicleService, AuthService authService) {
        this.vehicleService = vehicleService;
        this.authService = authService;
    }

    @GetMapping
    public ResponseEntity<List<VehicleResponse>> listVehicles(
            @AuthenticationPrincipal UserDetails principal,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long categoryId) {
        User currentUser = authService.getCurrentUserEntity(principal.getUsername());
        return ResponseEntity.ok(vehicleService.getVehicles(currentUser, search, type, status, categoryId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<VehicleResponse> getVehicle(
            @AuthenticationPrincipal UserDetails principal,
            @PathVariable Long id) {
        User currentUser = authService.getCurrentUserEntity(principal.getUsername());
        return ResponseEntity.ok(vehicleService.getVehicleById(currentUser, id));
    }

    @PostMapping
    public ResponseEntity<VehicleResponse> createVehicle(
            @AuthenticationPrincipal UserDetails principal,
            @Valid @RequestBody VehicleRequest request) {
        User currentUser = authService.getCurrentUserEntity(principal.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED).body(vehicleService.createVehicle(currentUser, request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<VehicleResponse> updateVehicle(
            @AuthenticationPrincipal UserDetails principal,
            @PathVariable Long id,
            @Valid @RequestBody VehicleRequest request) {
        User currentUser = authService.getCurrentUserEntity(principal.getUsername());
        return ResponseEntity.ok(vehicleService.updateVehicle(currentUser, id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteVehicle(
            @AuthenticationPrincipal UserDetails principal,
            @PathVariable Long id) {
        User currentUser = authService.getCurrentUserEntity(principal.getUsername());
        vehicleService.deleteVehicle(currentUser, id);
        return ResponseEntity.ok(Map.of("message", "Vehicle deleted successfully."));
    }
}
