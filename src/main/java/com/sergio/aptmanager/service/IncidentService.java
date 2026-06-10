package com.sergio.aptmanager.service;

import com.sergio.aptmanager.dto.IncidentRequest;
import com.sergio.aptmanager.exception.ResourceNotFoundException;
import com.sergio.aptmanager.model.Apartment;
import com.sergio.aptmanager.model.Incident;
import com.sergio.aptmanager.model.IncidentStatus;
import com.sergio.aptmanager.repository.ApartmentRepository;
import com.sergio.aptmanager.repository.IncidentRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class IncidentService {
    private final IncidentRepository incidentRepository;
    private final ApartmentRepository apartmentRepository;

    public IncidentService(IncidentRepository incidentRepository, ApartmentRepository apartmentRepository) {
        this.incidentRepository = incidentRepository;
        this.apartmentRepository = apartmentRepository;
    }

    public List<Incident> findAll() {
        return incidentRepository.findAll();
    }

    public Incident findById(Long id) {
        return incidentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Incidencia no encontrada con id " + id));
    }

    public Incident create(IncidentRequest request) {
        Incident incident = new Incident();
        fillIncidentFromRequest(incident, request);
        incident.setCreatedAt(LocalDateTime.now());
        return incidentRepository.save(incident);
    }

    public Incident update(Long id, IncidentRequest request) {
        Incident incident = findById(id);
        fillIncidentFromRequest(incident, request);
        return incidentRepository.save(incident);
    }

    public Incident changeStatus(Long id, IncidentStatus status) {
        Incident incident = findById(id);
        incident.setStatus(status);
        return incidentRepository.save(incident);
    }

    public void delete(Long id) {
        Incident incident = findById(id);
        incidentRepository.delete(incident);
    }

    private void fillIncidentFromRequest(Incident incident, IncidentRequest request) {
        Apartment apartment = apartmentRepository.findById(request.getApartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Apartamento no encontrado con id " + request.getApartmentId()));
        incident.setApartment(apartment);
        incident.setTitle(request.getTitle());
        incident.setDescription(request.getDescription());
        incident.setPriority(request.getPriority());
        incident.setStatus(request.getStatus());
    }
}
