package com.sergio.aptmanager.service;

import com.sergio.aptmanager.dto.GuestRequest;
import com.sergio.aptmanager.exception.ResourceNotFoundException;
import com.sergio.aptmanager.model.Guest;
import com.sergio.aptmanager.model.Reservation;
import com.sergio.aptmanager.repository.GuestRepository;
import com.sergio.aptmanager.repository.ReservationRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GuestService {
    private final GuestRepository guestRepository;
    private final ReservationRepository reservationRepository;

    public GuestService(GuestRepository guestRepository, ReservationRepository reservationRepository) {
        this.guestRepository = guestRepository;
        this.reservationRepository = reservationRepository;
    }

    public List<Guest> findAll() {
        return guestRepository.findAll();
    }

    public Guest findById(Long id) {
        return guestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Huesped no encontrado con id " + id));
    }

    public Guest create(GuestRequest request) {
        Guest guest = new Guest();
        fillGuestFromRequest(guest, request);
        return guestRepository.save(guest);
    }

    public Guest update(Long id, GuestRequest request) {
        Guest guest = findById(id);
        fillGuestFromRequest(guest, request);
        return guestRepository.save(guest);
    }

    public void delete(Long id) {
        Guest guest = findById(id);
        guestRepository.delete(guest);
    }

    public String exportToCsv() {
        StringBuilder csv = new StringBuilder();
        csv.append("id;reservaId;apartamento;nombre;apellidos;documento;fechaNacimiento;nacionalidad\n");
        for (Guest guest : guestRepository.findAll()) {
            csv.append(safe(guest.getId())).append(';')
                    .append(safe(guest.getReservation().getId())).append(';')
                    .append(safe(guest.getReservation().getApartment().getName())).append(';')
                    .append(safe(guest.getFirstName())).append(';')
                    .append(safe(guest.getLastName())).append(';')
                    .append(safe(guest.getIdentityDocument())).append(';')
                    .append(safe(guest.getBirthDate())).append(';')
                    .append(safe(guest.getNationality())).append('\n');
        }
        return csv.toString();
    }

    private void fillGuestFromRequest(Guest guest, GuestRequest request) {
        Reservation reservation = reservationRepository.findById(request.getReservationId())
                .orElseThrow(() -> new ResourceNotFoundException("Reserva no encontrada con id " + request.getReservationId()));
        guest.setReservation(reservation);
        guest.setFirstName(request.getFirstName());
        guest.setLastName(request.getLastName());
        guest.setIdentityDocument(request.getIdentityDocument());
        guest.setBirthDate(request.getBirthDate());
        guest.setNationality(request.getNationality());
    }

    private String safe(Object value) {
        if (value == null) {
            return "";
        }
        return value.toString().replace(";", ",").replace("\n", " ").replace("\r", " ");
    }
}
