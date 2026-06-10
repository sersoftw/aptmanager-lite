package com.sergio.aptmanager.controller;

import com.sergio.aptmanager.model.Apartment;
import com.sergio.aptmanager.service.ApartmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/apartamentos")
@CrossOrigin(origins = "*")
public class ApartmentController {
    private final ApartmentService apartmentService;

    public ApartmentController(ApartmentService apartmentService) {
        this.apartmentService = apartmentService;
    }

    @GetMapping
    public List<Apartment> findAll() {
        return apartmentService.findAll();
    }

    @GetMapping("/{id}")
    public Apartment findById(@PathVariable Long id) {
        return apartmentService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Apartment create(@Valid @RequestBody Apartment apartment) {
        return apartmentService.create(apartment);
    }

    @PutMapping("/{id}")
    public Apartment update(@PathVariable Long id, @Valid @RequestBody Apartment apartment) {
        return apartmentService.update(id, apartment);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        apartmentService.delete(id);
    }
}
