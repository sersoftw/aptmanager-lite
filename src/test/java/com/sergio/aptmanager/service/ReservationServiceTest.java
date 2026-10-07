package com.sergio.aptmanager.service;

import com.sergio.aptmanager.exception.BusinessException;
import com.sergio.aptmanager.model.Apartment;
import com.sergio.aptmanager.model.ApartmentStatus;
import com.sergio.aptmanager.model.Reservation;
import com.sergio.aptmanager.model.ReservationStatus;
import com.sergio.aptmanager.repository.ApartmentRepository;
import com.sergio.aptmanager.repository.CleaningTaskRepository;
import com.sergio.aptmanager.repository.ReservationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private ApartmentRepository apartmentRepository;

    @Mock
    private CleaningTaskRepository cleaningTaskRepository;

    @InjectMocks
    private ReservationService reservationService;

    private Apartment apartment;
    private Reservation reservation;

    @BeforeEach
    void setUp() {
        apartment = new Apartment();
        apartment.setId(10L);
        apartment.setStatus(ApartmentStatus.DISPONIBLE);

        reservation = new Reservation();
        reservation.setId(1L);
        reservation.setApartment(apartment);
        reservation.setCheckInDate(LocalDate.of(2026, 11, 10));
        reservation.setCheckOutDate(LocalDate.of(2026, 11, 15));
        reservation.setStatus(ReservationStatus.CANCELADA);

        when(reservationRepository.findById(1L))
                .thenReturn(Optional.of(reservation));
    }

    @ParameterizedTest
    @EnumSource(
            value = ReservationStatus.class,
            names = {"PENDIENTE", "CONFIRMADA"}
    )
    void rejectsReactivationWhenDatesAreOccupied(ReservationStatus status) {
        stubOverlap(true);

        assertThrows(
                BusinessException.class,
                () -> reservationService.changeStatus(1L, status)
        );

        assertEquals(ReservationStatus.CANCELADA, reservation.getStatus());
        assertEquals(ApartmentStatus.DISPONIBLE, apartment.getStatus());
        verify(reservationRepository, never()).save(any(Reservation.class));
        verifyNoInteractions(apartmentRepository, cleaningTaskRepository);
    }

    @ParameterizedTest
    @EnumSource(
            value = ReservationStatus.class,
            names = {"PENDIENTE", "CONFIRMADA"}
    )
    void allowsReactivationWhenDatesAreFree(ReservationStatus status) {
        stubOverlap(false);
        when(reservationRepository.save(reservation))
                .thenReturn(reservation);

        Reservation result = reservationService.changeStatus(1L, status);

        assertSame(reservation, result);
        assertEquals(status, result.getStatus());
        verify(reservationRepository).save(reservation);
        verify(apartmentRepository).save(apartment);
        verifyNoInteractions(cleaningTaskRepository);
    }

    private void stubOverlap(boolean overlaps) {
        when(reservationRepository.existsOverlappingReservation(
                10L,
                reservation.getCheckInDate(),
                reservation.getCheckOutDate(),
                List.of(
                        ReservationStatus.PENDIENTE,
                        ReservationStatus.CONFIRMADA
                ),
                1L
        )).thenReturn(overlaps);
    }
}
