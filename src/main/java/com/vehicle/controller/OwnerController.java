package com.vehicle.controller;

import com.vehicle.dto.OwnerRequest;
import com.vehicle.dto.OwnerResponse;
import com.vehicle.model.User;
import com.vehicle.service.AuthService;
import com.vehicle.service.OwnerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/owners")
public class OwnerController {

    private final OwnerService ownerService;
    private final AuthService authService;

    public OwnerController(OwnerService ownerService, AuthService authService) {
        this.ownerService = ownerService;
        this.authService = authService;
    }

    @GetMapping
    public ResponseEntity<List<OwnerResponse>> listOwners(
            @AuthenticationPrincipal UserDetails principal,
            @RequestParam(required = false) String search) {
        User currentUser = authService.getCurrentUserEntity(principal.getUsername());
        return ResponseEntity.ok(ownerService.getOwners(currentUser, search));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OwnerResponse> getOwner(
            @AuthenticationPrincipal UserDetails principal,
            @PathVariable Long id) {
        User currentUser = authService.getCurrentUserEntity(principal.getUsername());
        return ResponseEntity.ok(ownerService.getOwnerById(currentUser, id));
    }

    @PostMapping
    public ResponseEntity<OwnerResponse> createOwner(
            @AuthenticationPrincipal UserDetails principal,
            @Valid @RequestBody OwnerRequest request) {
        User currentUser = authService.getCurrentUserEntity(principal.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED).body(ownerService.createOwner(currentUser, request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<OwnerResponse> updateOwner(
            @AuthenticationPrincipal UserDetails principal,
            @PathVariable Long id,
            @Valid @RequestBody OwnerRequest request) {
        User currentUser = authService.getCurrentUserEntity(principal.getUsername());
        return ResponseEntity.ok(ownerService.updateOwner(currentUser, id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteOwner(
            @AuthenticationPrincipal UserDetails principal,
            @PathVariable Long id) {
        User currentUser = authService.getCurrentUserEntity(principal.getUsername());
        ownerService.deleteOwner(currentUser, id);
        return ResponseEntity.ok(Map.of("message", "Owner deleted successfully."));
    }
}
