package com.vehicle.service;

/**
 * // OOP CONCEPT: Interface & Strategy Polymorphism
 * Implemented by PdfReportGenerator and CsvReportGenerator to generate downloadable reports.
 */
public interface ReportGenerator {

    byte[] generateReport(String reportType, Long ownerId);

    String getFormatName();

    String getContentType();

    String getFileExtension();
}
