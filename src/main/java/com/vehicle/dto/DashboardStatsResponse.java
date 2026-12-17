package com.vehicle.dto;

import java.util.Map;

public class DashboardStatsResponse {
    private long totalVehicles;
    private long activeVehicles;
    private long inactiveVehicles;
    private long underMaintenanceVehicles;
    private long totalOwners;
    private long insuranceAlerts;
    private long unreadNotifications;
    private long upcomingMaintenanceCount;
    private double totalMaintenanceSpend;
    private Map<String, Long> vehiclesByType;
    private Map<String, Long> vehiclesByStatus;
    private Map<String, Double> monthlyMaintenanceCost;

    public long getTotalVehicles() { return totalVehicles; }
    public void setTotalVehicles(long totalVehicles) { this.totalVehicles = totalVehicles; }
    public long getActiveVehicles() { return activeVehicles; }
    public void setActiveVehicles(long activeVehicles) { this.activeVehicles = activeVehicles; }
    public long getInactiveVehicles() { return inactiveVehicles; }
    public void setInactiveVehicles(long inactiveVehicles) { this.inactiveVehicles = inactiveVehicles; }
    public long getUnderMaintenanceVehicles() { return underMaintenanceVehicles; }
    public void setUnderMaintenanceVehicles(long underMaintenanceVehicles) { this.underMaintenanceVehicles = underMaintenanceVehicles; }
    public long getTotalOwners() { return totalOwners; }
    public void setTotalOwners(long totalOwners) { this.totalOwners = totalOwners; }
    public long getInsuranceAlerts() { return insuranceAlerts; }
    public void setInsuranceAlerts(long insuranceAlerts) { this.insuranceAlerts = insuranceAlerts; }
    public long getUnreadNotifications() { return unreadNotifications; }
    public void setUnreadNotifications(long unreadNotifications) { this.unreadNotifications = unreadNotifications; }
    public long getUpcomingMaintenanceCount() { return upcomingMaintenanceCount; }
    public void setUpcomingMaintenanceCount(long upcomingMaintenanceCount) { this.upcomingMaintenanceCount = upcomingMaintenanceCount; }
    public double getTotalMaintenanceSpend() { return totalMaintenanceSpend; }
    public void setTotalMaintenanceSpend(double totalMaintenanceSpend) { this.totalMaintenanceSpend = totalMaintenanceSpend; }
    public Map<String, Long> getVehiclesByType() { return vehiclesByType; }
    public void setVehiclesByType(Map<String, Long> vehiclesByType) { this.vehiclesByType = vehiclesByType; }
    public Map<String, Long> getVehiclesByStatus() { return vehiclesByStatus; }
    public void setVehiclesByStatus(Map<String, Long> vehiclesByStatus) { this.vehiclesByStatus = vehiclesByStatus; }
    public Map<String, Double> getMonthlyMaintenanceCost() { return monthlyMaintenanceCost; }
    public void setMonthlyMaintenanceCost(Map<String, Double> monthlyMaintenanceCost) { this.monthlyMaintenanceCost = monthlyMaintenanceCost; }
}
