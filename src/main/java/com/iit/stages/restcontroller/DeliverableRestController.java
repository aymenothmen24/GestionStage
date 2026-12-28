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

import com.iit.stages.dto.DeliverableDto;
import com.iit.stages.service.CurrentUserService;
import com.iit.stages.service.DeliverableService;

import jakarta.validation.Valid;

/** Livrables d'un stage. Seul l'étudiant du stage peut ajouter et supprimer. */
@RestController
@RequestMapping("/api")
public class DeliverableRestController {

    private final DeliverableService deliverableService;
    private final CurrentUserService currentUserService;

    public DeliverableRestController(DeliverableService deliverableService, CurrentUserService currentUserService) {
        this.deliverableService = deliverableService;
        this.currentUserService = currentUserService;
    }

    @GetMapping("/internships/{internshipId}/deliverables")
    public List<DeliverableDto> findByInternship(@PathVariable Long internshipId) {
        currentUserService.findAllowedInternship(internshipId);
        return deliverableService.findByInternship(internshipId).stream().map(DeliverableDto::fromEntity).toList();
    }

    @PostMapping("/internships/{internshipId}/deliverables")
    @ResponseStatus(HttpStatus.CREATED)
    public DeliverableDto create(@PathVariable Long internshipId, @Valid @RequestBody DeliverableDto deliverable) {
        currentUserService.findAllowedInternship(internshipId);
        return DeliverableDto.fromEntity(deliverableService.create(internshipId, deliverable.toEntity()));
    }

    // L'adresse ne contient pas le stage : on le retrouve pour vérifier l'accès
    @DeleteMapping("/deliverables/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        currentUserService.checkAccess(deliverableService.findById(id).getInternship());
        deliverableService.delete(id);
    }
}
