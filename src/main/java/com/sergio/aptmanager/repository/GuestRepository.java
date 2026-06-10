package com.sergio.aptmanager.repository;

import com.sergio.aptmanager.model.Guest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GuestRepository extends JpaRepository<Guest, Long> {
    List<Guest> findByReservationId(Long reservationId);
}
