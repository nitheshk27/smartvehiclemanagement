package com.vehicle.controller;

import com.vehicle.exception.InvalidOperationException;
import com.vehicle.model.Owner;
import com.vehicle.model.Role;
import com.vehicle.model.User;
import com.vehicle.repository.OwnerRepository;
import com.vehicle.service.AuthService;
import com.vehicle.service.ReportGenerator;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * // OOP CONCEPT: Interface Polymorphism (Spring injects all ReportGenerator beans)
 */
@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final Map<String, ReportGenerator> generators;
    private final AuthService authService;
    private final OwnerRepository ownerRepository;

    public ReportController(Map<String, ReportGenerator> generators,
                            AuthService authService,
                            OwnerRepository ownerRepository) {
        this.generators = generators;
        this.authService = authService;
        this.ownerRepository = ownerRepository;
    }

    @GetMapping("/{reportType}")
    public ResponseEntity<byte[]> downloadReport(
            @AuthenticationPrincipal UserDetails principal,
            @PathVariable String reportType,
            @RequestParam(defaultValue = "pdf") String format) {

        User currentUser = authService.getCurrentUserEntity(principal.getUsername());
        Long ownerId = (currentUser.getRole() == Role.ADMIN)
                ? null
                : ownerRepository.findByUserId(currentUser.getId()).map(Owner::getId).orElse(-1L);

        ReportGenerator generator = resolveGenerator(format);
        byte[] data = generator.generateReport(reportType, ownerId);

        String filename = "svms-" + reportType.toLowerCase() + "-report." + generator.getFileExtension();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.parseMediaType(generator.getContentType()))
                .body(data);
    }

    private ReportGenerator resolveGenerator(String format) {
        String key = switch (format.trim().toLowerCase()) {
            case "pdf" -> "pdfReportGenerator";
            case "csv" -> "csvReportGenerator";
            default -> throw new InvalidOperationException("Unsupported report format: " + format + " (use pdf or csv)");
        };
        ReportGenerator generator = generators.get(key);
        if (generator == null) {
            throw new InvalidOperationException("Report generator not found for format: " + format);
        }
        return generator;
    }
}
