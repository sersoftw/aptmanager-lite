package com.sergio.aptmanager.dto;

public class DashboardDto {
    private long totalApartments;
    private long availableApartments;
    private long occupiedApartments;
    private long pendingCleaningApartments;
    private long maintenanceApartments;
    private long activeReservations;
    private long pendingCleanings;
    private long openIncidents;

    public DashboardDto(long totalApartments, long availableApartments, long occupiedApartments,
                        long pendingCleaningApartments, long maintenanceApartments,
                        long activeReservations, long pendingCleanings, long openIncidents) {
        this.totalApartments = totalApartments;
        this.availableApartments = availableApartments;
        this.occupiedApartments = occupiedApartments;
        this.pendingCleaningApartments = pendingCleaningApartments;
        this.maintenanceApartments = maintenanceApartments;
        this.activeReservations = activeReservations;
        this.pendingCleanings = pendingCleanings;
        this.openIncidents = openIncidents;
    }

    public long getTotalApartments() { return totalApartments; }
    public long getAvailableApartments() { return availableApartments; }
    public long getOccupiedApartments() { return occupiedApartments; }
    public long getPendingCleaningApartments() { return pendingCleaningApartments; }
    public long getMaintenanceApartments() { return maintenanceApartments; }
    public long getActiveReservations() { return activeReservations; }
    public long getPendingCleanings() { return pendingCleanings; }
    public long getOpenIncidents() { return openIncidents; }
}
