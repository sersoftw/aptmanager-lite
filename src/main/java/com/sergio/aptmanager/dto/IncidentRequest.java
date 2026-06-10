package com.sergio.aptmanager.dto;

import com.sergio.aptmanager.model.IncidentPriority;
import com.sergio.aptmanager.model.IncidentStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class IncidentRequest {
    @NotNull(message = "El apartamento es obligatorio")
    private Long apartmentId;

    @NotBlank(message = "El titulo es obligatorio")
    private String title;

    private String description;
    private IncidentPriority priority = IncidentPriority.MEDIA;
    private IncidentStatus status = IncidentStatus.ABIERTA;

    public Long getApartmentId() { return apartmentId; }
    public void setApartmentId(Long apartmentId) { this.apartmentId = apartmentId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public IncidentPriority getPriority() { return priority; }
    public void setPriority(IncidentPriority priority) { this.priority = priority; }
    public IncidentStatus getStatus() { return status; }
    public void setStatus(IncidentStatus status) { this.status = status; }
}
