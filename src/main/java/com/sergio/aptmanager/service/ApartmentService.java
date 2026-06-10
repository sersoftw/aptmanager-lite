package com.sergio.aptmanager.service;

import com.sergio.aptmanager.exception.ResourceNotFoundException;
import com.sergio.aptmanager.model.Apartment;
import com.sergio.aptmanager.repository.ApartmentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ApartmentService {
    private final ApartmentRepository apartmentRepository;

    public ApartmentService(ApartmentRepository apartmentRepository) {
        this.apartmentRepository = apartmentRepository;
    }

    public List<Apartment> findAll() {
        return apartmentRepository.findAll();
    }

    public Apartment findById(Long id) {
        return apartmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Apartamento no encontrado con id " + id));
    }

    public Apartment create(Apartment apartment) {
        return apartmentRepository.save(apartment);
    }

    public Apartment update(Long id, Apartment updatedApartment) {
        Apartment apartment = findById(id);
        apartment.setName(updatedApartment.getName());
        apartment.setAddress(updatedApartment.getAddress());
        apartment.setCity(updatedApartment.getCity());
        apartment.setCapacity(updatedApartment.getCapacity());
        apartment.setPricePerNight(updatedApartment.getPricePerNight());
        apartment.setStatus(updatedApartment.getStatus());
        apartment.setDescription(updatedApartment.getDescription());
        return apartmentRepository.save(apartment);
    }

    public void delete(Long id) {
        Apartment apartment = findById(id);
        apartmentRepository.delete(apartment);
    }
}
