package com.vehicle.service;

import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.vehicle.exception.InvalidOperationException;
import com.vehicle.model.InsuranceRecord;
import com.vehicle.model.MaintenanceRecord;
import com.vehicle.model.Vehicle;
import com.vehicle.model.VehicleUtils;
import com.vehicle.repository.InsuranceRepository;
import com.vehicle.repository.MaintenanceRepository;
import com.vehicle.repository.VehicleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * // OOP CONCEPT: Interface Implementation (ReportGenerator -> PdfReportGenerator)
 * Generates styled PDF reports for Vehicles, Maintenance, and Insurance using OpenPDF.
 */
@Service("pdfReportGenerator")
@Transactional(readOnly = true)
public class PdfReportGenerator implements ReportGenerator {

    private static final Color NAVY = new Color(15, 23, 42);
    private static final Color ACCENT_BLUE = new Color(37, 99, 235);
    private static final Color ALT_ROW = new Color(241, 245, 249);

    private final VehicleRepository vehicleRepository;
    private final MaintenanceRepository maintenanceRepository;
    private final InsuranceRepository insuranceRepository;

    public PdfReportGenerator(VehicleRepository vehicleRepository,
                              MaintenanceRepository maintenanceRepository,
                              InsuranceRepository insuranceRepository) {
        this.vehicleRepository = vehicleRepository;
        this.maintenanceRepository = maintenanceRepository;
        this.insuranceRepository = insuranceRepository;
    }

    @Override
    public byte[] generateReport(String reportType, Long ownerId) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            Document doc = new Document(PageSize.A4.rotate(), 28, 28, 32, 28);
            PdfWriter.getInstance(doc, baos);
            doc.open();

            String normalized = reportType.trim().toLowerCase();
            addBanner(doc, "Smart Vehicle Management System — " + normalized.toUpperCase() + " REPORT");

            switch (normalized) {
                case "vehicles" -> writeVehiclesTable(doc, ownerId);
                case "maintenance" -> writeMaintenanceTable(doc, ownerId);
                case "insurance" -> writeInsuranceTable(doc, ownerId);
                default -> throw new InvalidOperationException("Unsupported report type: " + reportType);
            }

            doc.close();
            return baos.toByteArray();
        } catch (InvalidOperationException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new InvalidOperationException("Failed to generate PDF report: " + ex.getMessage());
        }
    }

    @Override
    public String getFormatName() { return "PDF"; }

    @Override
    public String getContentType() { return "application/pdf"; }

    @Override
    public String getFileExtension() { return "pdf"; }

    private void addBanner(Document doc, String title) throws DocumentException {
        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, Color.WHITE);
        Font subFont = FontFactory.getFont(FontFactory.HELVETICA, 9, new Color(203, 213, 225));

        PdfPTable banner = new PdfPTable(1);
        banner.setWidthPercentage(100);
        PdfPCell cell = new PdfPCell();
        cell.setBackgroundColor(NAVY);
        cell.setPadding(14);
        cell.setBorder(Rectangle.NO_BORDER);
        cell.addElement(new Paragraph(title, titleFont));
        cell.addElement(new Paragraph("Generated on: "
                + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm"))
                + " | VTU 25BCS302 Fleet Analytics", subFont));
        banner.addCell(cell);
        banner.setSpacingAfter(14);
        doc.add(banner);
    }

    private void writeVehiclesTable(Document doc, Long ownerId) throws DocumentException {
        List<Vehicle> list = (ownerId == null)
                ? vehicleRepository.searchVehicles(null, null, null, null, null)
                : vehicleRepository.searchVehicles(ownerId, null, null, null, null);

        PdfPTable table = new PdfPTable(new float[]{1.4f, 1.4f, 2.0f, 1.0f, 1.6f, 1.3f, 1.3f, 1.2f});
        table.setWidthPercentage(100);
        addHeaders(table, "Reg. No", "Type", "Brand & Model", "Year", "Owner", "Est. Maint.", "Est. Prem.", "Status");

        int rowIdx = 0;
        for (Vehicle v : list) {
            boolean alt = (rowIdx++ % 2 == 1);
            addCell(table, VehicleUtils.formatRegistrationNumber(v.getRegistrationNumber()), alt);
            addCell(table, v.getVehicleCategoryLabel(), alt);
            addCell(table, v.getBrand() + " " + v.getModel(), alt);
            addCell(table, String.valueOf(v.getManufactureYear()), alt);
            addCell(table, v.getOwner() != null ? v.getOwner().getFullName() : "-", alt);
            addCell(table, String.format("Rs. %.2f", v.calculateMaintenanceCost()), alt);
            addCell(table, String.format("Rs. %.2f", v.calculateAnnualPremium()), alt);
            addCell(table, v.getStatus().name(), alt);
        }
        doc.add(table);
    }

    private void writeMaintenanceTable(Document doc, Long ownerId) throws DocumentException {
        List<MaintenanceRecord> list = (ownerId == null)
                ? maintenanceRepository.findAllDetailed()
                : maintenanceRepository.findAllDetailedByOwnerId(ownerId);

        PdfPTable table = new PdfPTable(new float[]{1.3f, 1.8f, 1.5f, 1.2f, 1.2f, 1.1f, 1.7f, 1.1f});
        table.setWidthPercentage(100);
        addHeaders(table, "Reg. No", "Vehicle", "Service Type", "Service Date", "Next Due", "Cost (INR)", "Service Center", "Status");

        int rowIdx = 0;
        for (MaintenanceRecord m : list) {
            boolean alt = (rowIdx++ % 2 == 1);
            addCell(table, VehicleUtils.formatRegistrationNumber(m.getVehicle().getRegistrationNumber()), alt);
            addCell(table, m.getVehicle().getBrand() + " " + m.getVehicle().getModel(), alt);
            addCell(table, m.getServiceType(), alt);
            addCell(table, String.valueOf(m.getServiceDate()), alt);
            addCell(table, m.getNextServiceDate() != null ? String.valueOf(m.getNextServiceDate()) : "-", alt);
            addCell(table, String.format("Rs. %.2f", m.getCost()), alt);
            addCell(table, m.getServiceCenter(), alt);
            addCell(table, m.getStatus().name(), alt);
        }
        doc.add(table);
    }

    private void writeInsuranceTable(Document doc, Long ownerId) throws DocumentException {
        List<InsuranceRecord> list = (ownerId == null)
                ? insuranceRepository.findAllDetailed()
                : insuranceRepository.findAllDetailedByOwnerId(ownerId);

        PdfPTable table = new PdfPTable(new float[]{1.3f, 1.6f, 1.5f, 1.5f, 1.2f, 1.2f, 1.2f, 1.2f});
        table.setWidthPercentage(100);
        addHeaders(table, "Reg. No", "Policy No", "Provider", "Policy Type", "Premium", "Coverage", "Expiry Date", "Status");

        int rowIdx = 0;
        for (InsuranceRecord i : list) {
            boolean alt = (rowIdx++ % 2 == 1);
            addCell(table, VehicleUtils.formatRegistrationNumber(i.getVehicle().getRegistrationNumber()), alt);
            addCell(table, i.getPolicyNumber(), alt);
            addCell(table, i.getProviderName(), alt);
            addCell(table, i.getPolicyType(), alt);
            addCell(table, String.format("Rs. %.2f", i.getPremiumAmount()), alt);
            addCell(table, String.format("Rs. %.0f", i.getCoverageAmount()), alt);
            addCell(table, String.valueOf(i.getExpiryDate()), alt);
            addCell(table, InsuranceService.computeStatus(i.getExpiryDate()).name(), alt);
        }
        doc.add(table);
    }

    private void addHeaders(PdfPTable table, String... headers) {
        Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.WHITE);
        for (String h : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(h, headerFont));
            cell.setBackgroundColor(ACCENT_BLUE);
            cell.setPadding(7);
            cell.setBorderColor(new Color(226, 232, 240));
            table.addCell(cell);
        }
    }

    private void addCell(PdfPTable table, String text, boolean alt) {
        Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 8.5f, new Color(30, 41, 59));
        PdfPCell cell = new PdfPCell(new Phrase(text != null ? text : "-", bodyFont));
        if (alt) cell.setBackgroundColor(ALT_ROW);
        cell.setPadding(6);
        cell.setBorderColor(new Color(226, 232, 240));
        table.addCell(cell);
    }
}
