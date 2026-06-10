package com.sergio.aptmanager.repository;

import com.sergio.aptmanager.model.CleaningStatus;
import com.sergio.aptmanager.model.CleaningTask;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CleaningTaskRepository extends JpaRepository<CleaningTask, Long> {
    long countByStatus(CleaningStatus status);
    boolean existsByReservationIdAndStatus(Long reservationId, CleaningStatus status);
}
