package com.vehicle.controller;

import com.vehicle.dto.InsuranceRequest;
import com.vehicle.dto.InsuranceResponse;
import com.vehicle.model.User;
import com.vehicle.service.AuthService;
import com.vehicle.service.InsuranceService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/insurance")
public class InsuranceController {

    private final InsuranceService insuranceService;
    private final AuthService authService;

    public InsuranceController(InsuranceService insuranceService, AuthService authService) {
        this.insuranceService = insuranceService;
        this.authService = authService;
    }

    @GetMapping
    public ResponseEntity<List<InsuranceResponse>> getAll(@AuthenticationPrincipal UserDetails principal) {
        User currentUser = authService.getCurrentUserEntity(principal.getUsername());
        return ResponseEntity.ok(insuranceService.getAllInsurance(currentUser));
    }

    @GetMapping("/vehicle/{vehicleId}")
    public ResponseEntity<List<InsuranceResponse>> getByVehicle(
            @AuthenticationPrincipal UserDetails principal,
            @PathVariable Long vehicleId) {
        User currentUser = authService.getCurrentUserEntity(principal.getUsername());
        return ResponseEntity.ok(insuranceService.getByVehicleId(currentUser, vehicleId));
    }

    @GetMapping("/status")
    public ResponseEntity<List<InsuranceResponse>> getAlerts(@AuthenticationPrincipal UserDetails principal) {
        User currentUser = authService.getCurrentUserEntity(principal.getUsername());
        return ResponseEntity.ok(insuranceService.getExpiringOrExpiredPolicies(currentUser));
    }

    @PostMapping
    public ResponseEntity<InsuranceResponse> create(
            @AuthenticationPrincipal UserDetails principal,
            @Valid @RequestBody InsuranceRequest request) {
        User currentUser = authService.getCurrentUserEntity(principal.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED).body(insuranceService.createInsurance(currentUser, request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<InsuranceResponse> update(
            @AuthenticationPrincipal UserDetails principal,
            @PathVariable Long id,
            @Valid @RequestBody InsuranceRequest request) {
        User currentUser = authService.getCurrentUserEntity(principal.getUsername());
        return ResponseEntity.ok(insuranceService.updateInsurance(currentUser, id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> delete(
            @AuthenticationPrincipal UserDetails principal,
            @PathVariable Long id) {
        User currentUser = authService.getCurrentUserEntity(principal.getUsername());
        insuranceService.deleteInsurance(currentUser, id);
        return ResponseEntity.ok(Map.of("message", "Insurance record deleted successfully."));
    }
}
