package com.sergio.aptmanager.service;

import com.sergio.aptmanager.dto.ReservationRequest;
import com.sergio.aptmanager.exception.BusinessException;
import com.sergio.aptmanager.exception.ResourceNotFoundException;
import com.sergio.aptmanager.model.*;
import com.sergio.aptmanager.repository.ApartmentRepository;
import com.sergio.aptmanager.repository.CleaningTaskRepository;
import com.sergio.aptmanager.repository.ReservationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class ReservationService {
    private final ReservationRepository reservationRepository;
    private final ApartmentRepository apartmentRepository;
    private final CleaningTaskRepository cleaningTaskRepository;

    public ReservationService(ReservationRepository reservationRepository,
                              ApartmentRepository apartmentRepository,
                              CleaningTaskRepository cleaningTaskRepository) {
        this.reservationRepository = reservationRepository;
        this.apartmentRepository = apartmentRepository;
        this.cleaningTaskRepository = cleaningTaskRepository;
    }

    public List<Reservation> findAll() {
        return reservationRepository.findAll();
    }

    public Reservation findById(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reserva no encontrada con id " + id));
    }

    @Transactional
    public Reservation create(ReservationRequest request) {
        Apartment apartment = findApartment(request.getApartmentId());
        validateCapacity(apartment, request.getNumberOfGuests());
        validateDates(request.getCheckInDate(), request.getCheckOutDate());
        validateNoOverlap(apartment.getId(), request.getCheckInDate(), request.getCheckOutDate(), null);

        Reservation reservation = new Reservation();
        fillReservationFromRequest(reservation, request, apartment);
        reservation.setTotalPrice(calculateTotalPrice(apartment, request.getCheckInDate(), request.getCheckOutDate()));

        updateApartmentStatusByReservationStatus(apartment, reservation.getStatus());
        apartmentRepository.save(apartment);
        return reservationRepository.save(reservation);
    }

    @Transactional
    public Reservation update(Long id, ReservationRequest request) {
        Reservation reservation = findById(id);
        Apartment apartment = findApartment(request.getApartmentId());
        validateCapacity(apartment, request.getNumberOfGuests());
        validateDates(request.getCheckInDate(), request.getCheckOutDate());
        validateNoOverlap(apartment.getId(), request.getCheckInDate(), request.getCheckOutDate(), id);

        fillReservationFromRequest(reservation, request, apartment);
        reservation.setTotalPrice(calculateTotalPrice(apartment, request.getCheckInDate(), request.getCheckOutDate()));

        updateApartmentStatusByReservationStatus(apartment, reservation.getStatus());
        apartmentRepository.save(apartment);

        if (reservation.getStatus() == ReservationStatus.FINALIZADA) {
            createCleaningTaskIfNeeded(reservation);
        }

        return reservationRepository.save(reservation);
    }

   @Transactional
    public Reservation changeStatus(Long id, ReservationStatus status) {
        Reservation reservation = findById(id);
    
        if (status == null) {
            throw new BusinessException("El estado es obligatorio");
        }
    
        if (status == ReservationStatus.PENDIENTE
                || status == ReservationStatus.CONFIRMADA) {
            validateDates(
                    reservation.getCheckInDate(),
                    reservation.getCheckOutDate()
            );
    
            validateNoOverlap(
                    reservation.getApartment().getId(),
                    reservation.getCheckInDate(),
                    reservation.getCheckOutDate(),
                    id
            );
    }

    reservation.setStatus(status);
    updateApartmentStatusByReservationStatus(
            reservation.getApartment(), status
    );
    apartmentRepository.save(reservation.getApartment());

    if (status == ReservationStatus.FINALIZADA) {
        createCleaningTaskIfNeeded(reservation);
    }

    return reservationRepository.save(reservation);
    }

    public void delete(Long id) {
        Reservation reservation = findById(id);
        reservationRepository.delete(reservation);
    }

    private Apartment findApartment(Long apartmentId) {
        return apartmentRepository.findById(apartmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Apartamento no encontrado con id " + apartmentId));
    }

    private void fillReservationFromRequest(Reservation reservation, ReservationRequest request, Apartment apartment) {
        reservation.setApartment(apartment);
        reservation.setCustomerName(request.getCustomerName());
        reservation.setCustomerEmail(request.getCustomerEmail());
        reservation.setCustomerPhone(request.getCustomerPhone());
        reservation.setCheckInDate(request.getCheckInDate());
        reservation.setCheckOutDate(request.getCheckOutDate());
        reservation.setNumberOfGuests(request.getNumberOfGuests());
        reservation.setStatus(request.getStatus() == null ? ReservationStatus.PENDIENTE : request.getStatus());
    }

    private BigDecimal calculateTotalPrice(Apartment apartment, LocalDate checkInDate, LocalDate checkOutDate) {
        long nights = ChronoUnit.DAYS.between(checkInDate, checkOutDate);
        return apartment.getPricePerNight().multiply(BigDecimal.valueOf(nights));
    }

    private void validateDates(LocalDate checkInDate, LocalDate checkOutDate) {
        if (checkInDate == null || checkOutDate == null) {
            throw new BusinessException("Las fechas de entrada y salida son obligatorias");
        }
        if (!checkOutDate.isAfter(checkInDate)) {
            throw new BusinessException("La fecha de salida debe ser posterior a la fecha de entrada");
        }
    }

    private void validateCapacity(Apartment apartment, Integer numberOfGuests) {
        if (numberOfGuests != null && apartment.getCapacity() != null && numberOfGuests > apartment.getCapacity()) {
            throw new BusinessException("La reserva supera la capacidad maxima del apartamento");
        }
    }

    private void validateNoOverlap(Long apartmentId, LocalDate checkInDate, LocalDate checkOutDate, Long reservationId) {
        boolean overlaps = reservationRepository.existsOverlappingReservation(
                apartmentId,
                checkInDate,
                checkOutDate,
                List.of(ReservationStatus.PENDIENTE, ReservationStatus.CONFIRMADA),
                reservationId
        );
        if (overlaps) {
            throw new BusinessException("Ya existe una reserva pendiente o confirmada para ese apartamento en esas fechas");
        }
    }

    private void updateApartmentStatusByReservationStatus(Apartment apartment, ReservationStatus status) {
        if (status == ReservationStatus.CONFIRMADA) {
            apartment.setStatus(ApartmentStatus.OCUPADO);
        } else if (status == ReservationStatus.FINALIZADA) {
            apartment.setStatus(ApartmentStatus.LIMPIEZA_PENDIENTE);
        } else if (status == ReservationStatus.CANCELADA) {
            apartment.setStatus(ApartmentStatus.DISPONIBLE);
        }
    }

    private void createCleaningTaskIfNeeded(Reservation reservation) {
        boolean exists = cleaningTaskRepository.existsByReservationIdAndStatus(reservation.getId(), CleaningStatus.PENDIENTE);
        if (!exists) {
            CleaningTask task = new CleaningTask();
            task.setApartment(reservation.getApartment());
            task.setReservation(reservation);
            task.setCleaningDate(reservation.getCheckOutDate());
            task.setStatus(CleaningStatus.PENDIENTE);
            task.setObservations("Limpieza generada automaticamente al finalizar la reserva " + reservation.getId());
            task.setAssignedStaff("Pendiente de asignar");
            cleaningTaskRepository.save(task);
        }
    }
}
