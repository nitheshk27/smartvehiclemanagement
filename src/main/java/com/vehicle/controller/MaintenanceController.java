package com.vehicle.controller;

import com.vehicle.dto.MaintenanceRequest;
import com.vehicle.dto.MaintenanceResponse;
import com.vehicle.model.User;
import com.vehicle.service.AuthService;
import com.vehicle.service.MaintenanceService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/maintenance")
public class MaintenanceController {

    private final MaintenanceService maintenanceService;
    private final AuthService authService;

    public MaintenanceController(MaintenanceService maintenanceService, AuthService authService) {
        this.maintenanceService = maintenanceService;
        this.authService = authService;
    }

    @GetMapping
    public ResponseEntity<List<MaintenanceResponse>> getAll(@AuthenticationPrincipal UserDetails principal) {
        User currentUser = authService.getCurrentUserEntity(principal.getUsername());
        return ResponseEntity.ok(maintenanceService.getAllMaintenance(currentUser));
    }

    @GetMapping("/{vehicleId:\\d+}")
    public ResponseEntity<List<MaintenanceResponse>> getByVehicle(
            @AuthenticationPrincipal UserDetails principal,
            @PathVariable Long vehicleId) {
        User currentUser = authService.getCurrentUserEntity(principal.getUsername());
        return ResponseEntity.ok(maintenanceService.getByVehicleId(currentUser, vehicleId));
    }

    @GetMapping("/upcoming")
    public ResponseEntity<List<MaintenanceResponse>> getUpcoming(@AuthenticationPrincipal UserDetails principal) {
        User currentUser = authService.getCurrentUserEntity(principal.getUsername());
        return ResponseEntity.ok(maintenanceService.getUpcomingMaintenance(currentUser));
    }

    @PostMapping
    public ResponseEntity<MaintenanceResponse> create(
            @AuthenticationPrincipal UserDetails principal,
            @Valid @RequestBody MaintenanceRequest request) {
        User currentUser = authService.getCurrentUserEntity(principal.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED).body(maintenanceService.createMaintenance(currentUser, request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MaintenanceResponse> update(
            @AuthenticationPrincipal UserDetails principal,
            @PathVariable Long id,
            @Valid @RequestBody MaintenanceRequest request) {
        User currentUser = authService.getCurrentUserEntity(principal.getUsername());
        return ResponseEntity.ok(maintenanceService.updateMaintenance(currentUser, id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> delete(
            @AuthenticationPrincipal UserDetails principal,
            @PathVariable Long id) {
        User currentUser = authService.getCurrentUserEntity(principal.getUsername());
        maintenanceService.deleteMaintenance(currentUser, id);
        return ResponseEntity.ok(Map.of("message", "Maintenance record deleted successfully."));
    }
}
