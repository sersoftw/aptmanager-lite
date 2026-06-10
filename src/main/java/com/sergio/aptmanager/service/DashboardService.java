package com.sergio.aptmanager.service;

import com.sergio.aptmanager.dto.DashboardDto;
import com.sergio.aptmanager.model.*;
import com.sergio.aptmanager.repository.ApartmentRepository;
import com.sergio.aptmanager.repository.CleaningTaskRepository;
import com.sergio.aptmanager.repository.IncidentRepository;
import com.sergio.aptmanager.repository.ReservationRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DashboardService {
    private final ApartmentRepository apartmentRepository;
    private final ReservationRepository reservationRepository;
    private final CleaningTaskRepository cleaningTaskRepository;
    private final IncidentRepository incidentRepository;

    public DashboardService(ApartmentRepository apartmentRepository,
                            ReservationRepository reservationRepository,
                            CleaningTaskRepository cleaningTaskRepository,
                            IncidentRepository incidentRepository) {
        this.apartmentRepository = apartmentRepository;
        this.reservationRepository = reservationRepository;
        this.cleaningTaskRepository = cleaningTaskRepository;
        this.incidentRepository = incidentRepository;
    }

    public DashboardDto getDashboard() {
        return new DashboardDto(
                apartmentRepository.count(),
                apartmentRepository.countByStatus(ApartmentStatus.DISPONIBLE),
                apartmentRepository.countByStatus(ApartmentStatus.OCUPADO),
                apartmentRepository.countByStatus(ApartmentStatus.LIMPIEZA_PENDIENTE),
                apartmentRepository.countByStatus(ApartmentStatus.MANTENIMIENTO),
                reservationRepository.countByStatusIn(List.of(ReservationStatus.PENDIENTE, ReservationStatus.CONFIRMADA)),
                cleaningTaskRepository.countByStatus(CleaningStatus.PENDIENTE),
                incidentRepository.countByStatusIn(List.of(IncidentStatus.ABIERTA, IncidentStatus.EN_PROCESO))
        );
    }
}
