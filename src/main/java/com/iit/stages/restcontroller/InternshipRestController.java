package com.iit.stages.restcontroller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.iit.stages.dto.InternshipDto;
import com.iit.stages.dto.ProgressDto;
import com.iit.stages.dto.StatisticsDto;
import com.iit.stages.entity.InternshipStatus;
import com.iit.stages.service.CurrentUserService;
import com.iit.stages.service.InternshipService;

import jakarta.validation.Valid;

/** Consultation d'un stage, avancement et statistiques. */
@RestController
@RequestMapping("/api/internships")
public class InternshipRestController {

    private final InternshipService internshipService;
    private final CurrentUserService currentUserService;

    public InternshipRestController(InternshipService internshipService, CurrentUserService currentUserService) {
        this.internshipService = internshipService;
        this.currentUserService = currentUserService;
    }

    // SecurityConfig vérifie le rôle ; findAllowedInternship vérifie que ce stage concerne l'utilisateur
    @GetMapping("/{id}")
    public InternshipDto findById(@PathVariable Long id) {
        return InternshipDto.fromEntity(currentUserService.findAllowedInternship(id));
    }

    @PutMapping("/{id}/progress")
    public InternshipDto declareProgress(@PathVariable Long id, @Valid @RequestBody ProgressDto progress) {
        currentUserService.findAllowedInternship(id);
        return InternshipDto.fromEntity(
                internshipService.declareProgress(id, progress.progress(), progress.note()));
    }

    @GetMapping("/statistics")
    public StatisticsDto getStatistics() {
        return new StatisticsDto(
                internshipService.countAll(),
                internshipService.countByStatus(InternshipStatus.PLANNED),
                internshipService.countByStatus(InternshipStatus.IN_PROGRESS),
                internshipService.countByStatus(InternshipStatus.COMPLETED));
    }
}
