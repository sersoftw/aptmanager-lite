package com.sergio.aptmanager.dto;

import com.sergio.aptmanager.model.ReservationStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public class ReservationRequest {
    @NotNull(message = "El apartamento es obligatorio")
    private Long apartmentId;

    @NotBlank(message = "El nombre del cliente es obligatorio")
    private String customerName;

    @Email(message = "El email no tiene un formato valido")
    private String customerEmail;

    @NotBlank(message = "El telefono es obligatorio")
    private String customerPhone;

    @NotNull(message = "La fecha de entrada es obligatoria")
    private LocalDate checkInDate;

    @NotNull(message = "La fecha de salida es obligatoria")
    private LocalDate checkOutDate;

    @Min(value = 1, message = "Debe haber al menos un huesped")
    private Integer numberOfGuests;

    private ReservationStatus status = ReservationStatus.PENDIENTE;

    public Long getApartmentId() { return apartmentId; }
    public void setApartmentId(Long apartmentId) { this.apartmentId = apartmentId; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public String getCustomerEmail() { return customerEmail; }
    public void setCustomerEmail(String customerEmail) { this.customerEmail = customerEmail; }
    public String getCustomerPhone() { return customerPhone; }
    public void setCustomerPhone(String customerPhone) { this.customerPhone = customerPhone; }
    public LocalDate getCheckInDate() { return checkInDate; }
    public void setCheckInDate(LocalDate checkInDate) { this.checkInDate = checkInDate; }
    public LocalDate getCheckOutDate() { return checkOutDate; }
    public void setCheckOutDate(LocalDate checkOutDate) { this.checkOutDate = checkOutDate; }
    public Integer getNumberOfGuests() { return numberOfGuests; }
    public void setNumberOfGuests(Integer numberOfGuests) { this.numberOfGuests = numberOfGuests; }
    public ReservationStatus getStatus() { return status; }
    public void setStatus(ReservationStatus status) { this.status = status; }
}
