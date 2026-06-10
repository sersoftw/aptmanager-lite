package com.sergio.aptmanager.repository;

import com.sergio.aptmanager.model.Apartment;
import com.sergio.aptmanager.model.ApartmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApartmentRepository extends JpaRepository<Apartment, Long> {
    long countByStatus(ApartmentStatus status);
}
