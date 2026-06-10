package com.sergio.aptmanager.service;

import com.sergio.aptmanager.dto.CleaningTaskRequest;
import com.sergio.aptmanager.exception.ResourceNotFoundException;
import com.sergio.aptmanager.model.*;
import com.sergio.aptmanager.repository.ApartmentRepository;
import com.sergio.aptmanager.repository.CleaningTaskRepository;
import com.sergio.aptmanager.repository.ReservationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CleaningTaskService {
    private final CleaningTaskRepository cleaningTaskRepository;
    private final ApartmentRepository apartmentRepository;
    private final ReservationRepository reservationRepository;

    public CleaningTaskService(CleaningTaskRepository cleaningTaskRepository,
                               ApartmentRepository apartmentRepository,
                               ReservationRepository reservationRepository) {
        this.cleaningTaskRepository = cleaningTaskRepository;
        this.apartmentRepository = apartmentRepository;
        this.reservationRepository = reservationRepository;
    }

    public List<CleaningTask> findAll() {
        return cleaningTaskRepository.findAll();
    }

    public CleaningTask findById(Long id) {
        return cleaningTaskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tarea de limpieza no encontrada con id " + id));
    }

    public CleaningTask create(CleaningTaskRequest request) {
        CleaningTask task = new CleaningTask();
        fillTaskFromRequest(task, request);
        return cleaningTaskRepository.save(task);
    }

    @Transactional
    public CleaningTask update(Long id, CleaningTaskRequest request) {
        CleaningTask task = findById(id);
        fillTaskFromRequest(task, request);
        updateApartmentStatusAfterCleaning(task);
        return cleaningTaskRepository.save(task);
    }

    @Transactional
    public CleaningTask changeStatus(Long id, CleaningStatus status) {
        CleaningTask task = findById(id);
        task.setStatus(status);
        updateApartmentStatusAfterCleaning(task);
        return cleaningTaskRepository.save(task);
    }

    public void delete(Long id) {
        CleaningTask task = findById(id);
        cleaningTaskRepository.delete(task);
    }

    private void fillTaskFromRequest(CleaningTask task, CleaningTaskRequest request) {
        Apartment apartment = apartmentRepository.findById(request.getApartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Apartamento no encontrado con id " + request.getApartmentId()));
        task.setApartment(apartment);

        if (request.getReservationId() != null) {
            Reservation reservation = reservationRepository.findById(request.getReservationId())
                    .orElseThrow(() -> new ResourceNotFoundException("Reserva no encontrada con id " + request.getReservationId()));
            task.setReservation(reservation);
        }

        task.setCleaningDate(request.getCleaningDate());
        task.setStatus(request.getStatus() == null ? CleaningStatus.PENDIENTE : request.getStatus());
        task.setObservations(request.getObservations());
        task.setAssignedStaff(request.getAssignedStaff());
    }

    private void updateApartmentStatusAfterCleaning(CleaningTask task) {
        if (task.getStatus() == CleaningStatus.COMPLETADA) {
            Apartment apartment = task.getApartment();
            apartment.setStatus(ApartmentStatus.DISPONIBLE);
            apartmentRepository.save(apartment);
        } else if (task.getStatus() == CleaningStatus.PENDIENTE || task.getStatus() == CleaningStatus.EN_PROCESO) {
            Apartment apartment = task.getApartment();
            apartment.setStatus(ApartmentStatus.LIMPIEZA_PENDIENTE);
            apartmentRepository.save(apartment);
        }
    }
}
