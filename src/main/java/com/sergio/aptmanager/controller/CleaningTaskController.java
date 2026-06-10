package com.sergio.aptmanager.controller;

import com.sergio.aptmanager.dto.CleaningTaskRequest;
import com.sergio.aptmanager.model.CleaningStatus;
import com.sergio.aptmanager.model.CleaningTask;
import com.sergio.aptmanager.service.CleaningTaskService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/limpiezas")
@CrossOrigin(origins = "*")
public class CleaningTaskController {
    private final CleaningTaskService cleaningTaskService;

    public CleaningTaskController(CleaningTaskService cleaningTaskService) {
        this.cleaningTaskService = cleaningTaskService;
    }

    @GetMapping
    public List<CleaningTask> findAll() {
        return cleaningTaskService.findAll();
    }

    @GetMapping("/{id}")
    public CleaningTask findById(@PathVariable Long id) {
        return cleaningTaskService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CleaningTask create(@Valid @RequestBody CleaningTaskRequest request) {
        return cleaningTaskService.create(request);
    }

    @PutMapping("/{id}")
    public CleaningTask update(@PathVariable Long id, @Valid @RequestBody CleaningTaskRequest request) {
        return cleaningTaskService.update(id, request);
    }

    @PatchMapping("/{id}/estado")
    public CleaningTask changeStatus(@PathVariable Long id, @RequestParam CleaningStatus status) {
        return cleaningTaskService.changeStatus(id, status);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        cleaningTaskService.delete(id);
    }
}
