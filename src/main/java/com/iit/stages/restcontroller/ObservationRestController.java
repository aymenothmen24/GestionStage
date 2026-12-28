package com.iit.stages.restcontroller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.iit.stages.dto.ObservationDto;
import com.iit.stages.service.CurrentUserService;
import com.iit.stages.service.ObservationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class ObservationRestController {

    private final ObservationService observationService;
    private final CurrentUserService currentUserService;

    public ObservationRestController(ObservationService observationService, CurrentUserService currentUserService) {
        this.observationService = observationService;
        this.currentUserService = currentUserService;
    }

    @GetMapping("/internships/{internshipId}/observations")
    public List<ObservationDto> findByInternship(@PathVariable Long internshipId) {
        currentUserService.findAllowedInternship(internshipId);
        return observationService.findByInternship(internshipId).stream().map(ObservationDto::from).toList();
    }

    @PostMapping("/internships/{internshipId}/observations")
    @ResponseStatus(HttpStatus.CREATED)
    public ObservationDto create(@PathVariable Long internshipId, @Valid @RequestBody ObservationDto observationDto) {
        currentUserService.findAllowedInternship(internshipId);
        return ObservationDto.from(observationService.create(internshipId, observationDto.toEntity()));
    }

    @DeleteMapping("/observations/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        currentUserService.checkAccess(observationService.findById(id).getInternship());
        observationService.delete(id);
    }
}
