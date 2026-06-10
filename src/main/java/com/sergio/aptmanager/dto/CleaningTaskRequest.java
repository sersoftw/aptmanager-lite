package com.sergio.aptmanager.dto;

import com.sergio.aptmanager.model.CleaningStatus;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public class CleaningTaskRequest {
    @NotNull(message = "El apartamento es obligatorio")
    private Long apartmentId;

    private Long reservationId;

    @NotNull(message = "La fecha de limpieza es obligatoria")
    private LocalDate cleaningDate;

    private CleaningStatus status = CleaningStatus.PENDIENTE;
    private String observations;
    private String assignedStaff;

    public Long getApartmentId() { return apartmentId; }
    public void setApartmentId(Long apartmentId) { this.apartmentId = apartmentId; }
    public Long getReservationId() { return reservationId; }
    public void setReservationId(Long reservationId) { this.reservationId = reservationId; }
    public LocalDate getCleaningDate() { return cleaningDate; }
    public void setCleaningDate(LocalDate cleaningDate) { this.cleaningDate = cleaningDate; }
    public CleaningStatus getStatus() { return status; }
    public void setStatus(CleaningStatus status) { this.status = status; }
    public String getObservations() { return observations; }
    public void setObservations(String observations) { this.observations = observations; }
    public String getAssignedStaff() { return assignedStaff; }
    public void setAssignedStaff(String assignedStaff) { this.assignedStaff = assignedStaff; }
}
