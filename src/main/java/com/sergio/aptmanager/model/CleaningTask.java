package com.sergio.aptmanager.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

@Entity
@Table(name = "cleaning_tasks")
public class CleaningTask {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "apartment_id", nullable = false)
    private Apartment apartment;

    @ManyToOne
    @JoinColumn(name = "reservation_id")
    private Reservation reservation;

    @NotNull(message = "La fecha de limpieza es obligatoria")
    @Column(nullable = false)
    private LocalDate cleaningDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CleaningStatus status = CleaningStatus.PENDIENTE;

    @Column(length = 1000)
    private String observations;

    private String assignedStaff;

    public CleaningTask() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Apartment getApartment() { return apartment; }
    public void setApartment(Apartment apartment) { this.apartment = apartment; }
    public Reservation getReservation() { return reservation; }
    public void setReservation(Reservation reservation) { this.reservation = reservation; }
    public LocalDate getCleaningDate() { return cleaningDate; }
    public void setCleaningDate(LocalDate cleaningDate) { this.cleaningDate = cleaningDate; }
    public CleaningStatus getStatus() { return status; }
    public void setStatus(CleaningStatus status) { this.status = status; }
    public String getObservations() { return observations; }
    public void setObservations(String observations) { this.observations = observations; }
    public String getAssignedStaff() { return assignedStaff; }
    public void setAssignedStaff(String assignedStaff) { this.assignedStaff = assignedStaff; }
}
