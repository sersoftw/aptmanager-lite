package com.sergio.aptmanager.repository;

import com.sergio.aptmanager.model.Reservation;
import com.sergio.aptmanager.model.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Collection;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    long countByStatusIn(Collection<ReservationStatus> statuses);

    @Query("""
            select count(r) > 0
            from Reservation r
            where r.apartment.id = :apartmentId
              and r.status in :statuses
              and r.checkInDate < :newCheckOut
              and r.checkOutDate > :newCheckIn
              and (:reservationId is null or r.id <> :reservationId)
            """)
    boolean existsOverlappingReservation(
            @Param("apartmentId") Long apartmentId,
            @Param("newCheckIn") LocalDate newCheckIn,
            @Param("newCheckOut") LocalDate newCheckOut,
            @Param("statuses") Collection<ReservationStatus> statuses,
            @Param("reservationId") Long reservationId
    );
}
