package com.sergio.aptmanager.config;

import com.sergio.aptmanager.dto.GuestRequest;
import com.sergio.aptmanager.dto.IncidentRequest;
import com.sergio.aptmanager.dto.ReservationRequest;
import com.sergio.aptmanager.model.*;
import com.sergio.aptmanager.repository.ApartmentRepository;
import com.sergio.aptmanager.service.GuestService;
import com.sergio.aptmanager.service.IncidentService;
import com.sergio.aptmanager.service.ReservationService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
public class DataInitializer implements CommandLineRunner {
    private final ApartmentRepository apartmentRepository;
    private final ReservationService reservationService;
    private final GuestService guestService;
    private final IncidentService incidentService;

    public DataInitializer(ApartmentRepository apartmentRepository,
                           ReservationService reservationService,
                           GuestService guestService,
                           IncidentService incidentService) {
        this.apartmentRepository = apartmentRepository;
        this.reservationService = reservationService;
        this.guestService = guestService;
        this.incidentService = incidentService;
    }

    @Override
    public void run(String... args) {
        if (apartmentRepository.count() > 0) {
            return;
        }

        Apartment apt1 = apartmentRepository.save(new Apartment(
                "Apartamento Centro Sevilla",
                "Calle Sierpes 12",
                "Sevilla",
                4,
                new BigDecimal("95.00"),
                ApartmentStatus.DISPONIBLE,
                "Apartamento centrico para turismo urbano."
        ));

        Apartment apt2 = apartmentRepository.save(new Apartment(
                "Atico Triana",
                "Calle Betis 21",
                "Sevilla",
                3,
                new BigDecimal("120.00"),
                ApartmentStatus.DISPONIBLE,
                "Atico con terraza cerca del rio."
        ));

        Apartment apt3 = apartmentRepository.save(new Apartment(
                "Estudio Alameda",
                "Alameda de Hercules 8",
                "Sevilla",
                2,
                new BigDecimal("70.00"),
                ApartmentStatus.MANTENIMIENTO,
                "Estudio economico pendiente de revision de climatizacion."
        ));

        ReservationRequest reservationRequest = new ReservationRequest();
        reservationRequest.setApartmentId(apt1.getId());
        reservationRequest.setCustomerName("Laura Martin");
        reservationRequest.setCustomerEmail("laura.martin@example.com");
        reservationRequest.setCustomerPhone("600111222");
        reservationRequest.setCheckInDate(LocalDate.now().plusDays(5));
        reservationRequest.setCheckOutDate(LocalDate.now().plusDays(8));
        reservationRequest.setNumberOfGuests(2);
        reservationRequest.setStatus(ReservationStatus.CONFIRMADA);
        Reservation reservation = reservationService.create(reservationRequest);

        GuestRequest guestRequest = new GuestRequest();
        guestRequest.setReservationId(reservation.getId());
        guestRequest.setFirstName("Laura");
        guestRequest.setLastName("Martin Ruiz");
        guestRequest.setIdentityDocument("12345678A");
        guestRequest.setBirthDate(LocalDate.of(1992, 4, 12));
        guestRequest.setNationality("Espana");
        guestService.create(guestRequest);

        IncidentRequest incidentRequest = new IncidentRequest();
        incidentRequest.setApartmentId(apt2.getId());
        incidentRequest.setTitle("WiFi con baja velocidad");
        incidentRequest.setDescription("El cliente indica que la conexion WiFi funciona de forma intermitente.");
        incidentRequest.setPriority(IncidentPriority.MEDIA);
        incidentRequest.setStatus(IncidentStatus.ABIERTA);
        incidentService.create(incidentRequest);
    }
}
