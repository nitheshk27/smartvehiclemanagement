package com.vehicle.controller;

import com.vehicle.dto.NotificationResponse;
import com.vehicle.model.User;
import com.vehicle.service.AuthService;
import com.vehicle.service.InsuranceService;
import com.vehicle.service.NotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;
    private final InsuranceService insuranceService;
    private final AuthService authService;

    public NotificationController(NotificationService notificationService,
                                  InsuranceService insuranceService,
                                  AuthService authService) {
        this.notificationService = notificationService;
        this.insuranceService = insuranceService;
        this.authService = authService;
    }

    @GetMapping
    public ResponseEntity<List<NotificationResponse>> getNotifications(@AuthenticationPrincipal UserDetails principal) {
        User currentUser = authService.getCurrentUserEntity(principal.getUsername());
        return ResponseEntity.ok(notificationService.getNotifications(currentUser));
    }

    @PutMapping("/{id}/read")
    public ResponseEntity<NotificationResponse> markRead(
            @AuthenticationPrincipal UserDetails principal,
            @PathVariable Long id) {
        User currentUser = authService.getCurrentUserEntity(principal.getUsername());
        return ResponseEntity.ok(notificationService.markAsRead(currentUser, id));
    }

    @PutMapping("/read-all")
    public ResponseEntity<Map<String, String>> markAllRead(@AuthenticationPrincipal UserDetails principal) {
        User currentUser = authService.getCurrentUserEntity(principal.getUsername());
        notificationService.markAllAsRead(currentUser);
        return ResponseEntity.ok(Map.of("message", "All notifications marked as read."));
    }

    @PostMapping("/check-expiry")
    public ResponseEntity<Map<String, Object>> triggerExpiryCheck() {
        int generated = insuranceService.checkAndGenerateExpiryNotifications();
        return ResponseEntity.ok(Map.of("generatedNotifications", generated));
    }
}
