package com.iit.stages.controller;

import java.util.Optional;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.iit.stages.entity.Internship;
import com.iit.stages.entity.Student;
import com.iit.stages.service.CurrentUserService;
import com.iit.stages.service.InternshipService;
import com.iit.stages.service.MeetingService;
import com.iit.stages.service.ObservationService;

/** Espace de l'étudiant stagiaire. */
@Controller
@RequestMapping("/student")
public class StudentSpaceController {

    private final CurrentUserService currentUserService;
    private final InternshipService internshipService;
    private final MeetingService meetingService;
    private final ObservationService observationService;

    public StudentSpaceController(CurrentUserService currentUserService, InternshipService internshipService,
            MeetingService meetingService, ObservationService observationService) {
        this.currentUserService = currentUserService;
        this.internshipService = internshipService;
        this.meetingService = meetingService;
        this.observationService = observationService;
    }

    // Sans stage, la page affiche simplement un message
    @GetMapping
    public String dashboard(Model model) {
        Student student = currentUserService.getCurrentStudent();
        model.addAttribute("student", student);

        Optional<Internship> internship = internshipService.findByStudent(student.getId());
        if (internship.isPresent()) {
            model.addAttribute("internship", internship.get());
            model.addAttribute("meetings", meetingService.findByInternship(internship.get().getId()));
        }
        return "student/dashboard";
    }

    // Le formulaire est envoyé par JavaScript (CSR)
    @GetMapping("/progress")
    public String progress(Model model) {
        return showInternshipPage("student/progress", model);
    }

    // Les livrables sont chargés par JavaScript (CSR)
    @GetMapping("/deliverables")
    public String deliverables(Model model) {
        return showInternshipPage("student/deliverables", model);
    }

    @GetMapping("/observations")
    public String observations(Model model) {
        Optional<Internship> internship = findCurrentInternship();
        if (internship.isEmpty()) {
            return "redirect:/student";
        }
        model.addAttribute("observations", observationService.findByInternship(internship.get().getId()));
        return "student/observations";
    }

    // Ces pages ont besoin d'un stage : sinon, retour au tableau de bord
    private String showInternshipPage(String page, Model model) {
        Optional<Internship> internship = findCurrentInternship();
        if (internship.isEmpty()) {
            return "redirect:/student";
        }
        model.addAttribute("internship", internship.get());
        return page;
    }

    private Optional<Internship> findCurrentInternship() {
        return internshipService.findByStudent(currentUserService.getCurrentStudent().getId());
    }
}
