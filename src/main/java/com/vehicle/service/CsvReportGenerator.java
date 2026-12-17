package com.vehicle.service;

import com.vehicle.exception.InvalidOperationException;
import com.vehicle.model.InsuranceRecord;
import com.vehicle.model.MaintenanceRecord;
import com.vehicle.model.Vehicle;
import com.vehicle.model.VehicleUtils;
import com.vehicle.repository.InsuranceRepository;
import com.vehicle.repository.MaintenanceRepository;
import com.vehicle.repository.VehicleRepository;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * // OOP CONCEPT: Interface Implementation (ReportGenerator -> CsvReportGenerator)
 * Generates RFC-4180 compliant CSV exports for Vehicles, Maintenance, and Insurance.
 */
@Service("csvReportGenerator")
@Transactional(readOnly = true)
public class CsvReportGenerator implements ReportGenerator {

    private final VehicleRepository vehicleRepository;
    private final MaintenanceRepository maintenanceRepository;
    private final InsuranceRepository insuranceRepository;

    public CsvReportGenerator(VehicleRepository vehicleRepository,
                              MaintenanceRepository maintenanceRepository,
                              InsuranceRepository insuranceRepository) {
        this.vehicleRepository = vehicleRepository;
        this.maintenanceRepository = maintenanceRepository;
        this.insuranceRepository = insuranceRepository;
    }

    @Override
    public byte[] generateReport(String reportType, Long ownerId) {
        String normalized = reportType.trim().toLowerCase();
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             OutputStreamWriter writer = new OutputStreamWriter(baos, StandardCharsets.UTF_8)) {

            switch (normalized) {
                case "vehicles" -> writeVehiclesCsv(writer, ownerId);
                case "maintenance" -> writeMaintenanceCsv(writer, ownerId);
                case "insurance" -> writeInsuranceCsv(writer, ownerId);
                default -> throw new InvalidOperationException("Unsupported report type: " + reportType);
            }
            return baos.toByteArray();
        } catch (InvalidOperationException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new InvalidOperationException("Failed to generate CSV report: " + ex.getMessage());
        }
    }

    @Override
    public String getFormatName() { return "CSV"; }

    @Override
    public String getContentType() { return "text/csv"; }

    @Override
    public String getFileExtension() { return "csv"; }

    private void writeVehiclesCsv(OutputStreamWriter writer, Long ownerId) throws Exception {
        List<Vehicle> list = vehicleRepository.searchVehicles(ownerId, null, null, null, null);
        try (CSVPrinter csv = new CSVPrinter(writer, CSVFormat.DEFAULT.builder()
                .setHeader("ID", "Registration", "Type", "Brand", "Model", "Year", "Color",
                        "Owner", "Category", "OdometerKM", "EstMaintenanceINR", "EstPremiumINR", "Status")
                .build())) {
            for (Vehicle v : list) {
                csv.printRecord(
                        v.getId(),
                        VehicleUtils.formatRegistrationNumber(v.getRegistrationNumber()),
                        v.getVehicleCategoryLabel(),
                        v.getBrand(),
                        v.getModel(),
                        v.getManufactureYear(),
                        v.getColor(),
                        v.getOwner() != null ? v.getOwner().getFullName() : "",
                        v.getCategory() != null ? v.getCategory().getName() : "",
                        v.getOdometerKm(),
                        v.calculateMaintenanceCost(),
                        v.calculateAnnualPremium(),
                        v.getStatus().name()
                );
            }
        }
    }

    private void writeMaintenanceCsv(OutputStreamWriter writer, Long ownerId) throws Exception {
        List<MaintenanceRecord> list = (ownerId == null)
                ? maintenanceRepository.findAllDetailed()
                : maintenanceRepository.findAllDetailedByOwnerId(ownerId);
        try (CSVPrinter csv = new CSVPrinter(writer, CSVFormat.DEFAULT.builder()
                .setHeader("ID", "Registration", "Vehicle", "Owner", "ServiceType",
                        "ServiceDate", "NextServiceDate", "CostINR", "ServiceCenter", "Status")
                .build())) {
            for (MaintenanceRecord m : list) {
                csv.printRecord(
                        m.getId(),
                        VehicleUtils.formatRegistrationNumber(m.getVehicle().getRegistrationNumber()),
                        m.getVehicle().getBrand() + " " + m.getVehicle().getModel(),
                        m.getVehicle().getOwner() != null ? m.getVehicle().getOwner().getFullName() : "",
                        m.getServiceType(),
                        m.getServiceDate(),
                        m.getNextServiceDate(),
                        m.getCost(),
                        m.getServiceCenter(),
                        m.getStatus().name()
                );
            }
        }
    }

    private void writeInsuranceCsv(OutputStreamWriter writer, Long ownerId) throws Exception {
        List<InsuranceRecord> list = (ownerId == null)
                ? insuranceRepository.findAllDetailed()
                : insuranceRepository.findAllDetailedByOwnerId(ownerId);
        try (CSVPrinter csv = new CSVPrinter(writer, CSVFormat.DEFAULT.builder()
                .setHeader("ID", "Registration", "Vehicle", "PolicyNumber", "Provider",
                        "PolicyType", "PremiumINR", "CoverageINR", "StartDate", "ExpiryDate", "Status")
                .build())) {
            for (InsuranceRecord i : list) {
                csv.printRecord(
                        i.getId(),
                        VehicleUtils.formatRegistrationNumber(i.getVehicle().getRegistrationNumber()),
                        i.getVehicle().getBrand() + " " + i.getVehicle().getModel(),
                        i.getPolicyNumber(),
                        i.getProviderName(),
                        i.getPolicyType(),
                        i.getPremiumAmount(),
                        i.getCoverageAmount(),
                        i.getStartDate(),
                        i.getExpiryDate(),
                        InsuranceService.computeStatus(i.getExpiryDate()).name()
                );
            }
        }
    }
}
