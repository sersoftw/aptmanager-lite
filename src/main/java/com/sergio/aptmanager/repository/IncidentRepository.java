package com.sergio.aptmanager.repository;

import com.sergio.aptmanager.model.Incident;
import com.sergio.aptmanager.model.IncidentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;

public interface IncidentRepository extends JpaRepository<Incident, Long> {
    long countByStatusIn(Collection<IncidentStatus> statuses);
}
