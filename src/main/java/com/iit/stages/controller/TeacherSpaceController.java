package com.iit.stages.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.iit.stages.entity.Teacher;
import com.iit.stages.service.BusinessException;
import com.iit.stages.service.CurrentUserService;
import com.iit.stages.service.InternshipService;
import com.iit.stages.service.StudentService;

/** Espace de l'enseignant encadrant. */
@Controller
@RequestMapping("/teacher")
public class TeacherSpaceController {

    private final CurrentUserService currentUserService;
    private final StudentService studentService;
    private final InternshipService internshipService;

    public TeacherSpaceController(CurrentUserService currentUserService, StudentService studentService,
            InternshipService internshipService) {
        this.currentUserService = currentUserService;
        this.studentService = studentService;
        this.internshipService = internshipService;
    }

    @GetMapping
    public String dashboard(Model model) {
        Teacher teacher = currentUserService.getCurrentTeacher();
        model.addAttribute("teacher", teacher);
        model.addAttribute("students", studentService.findByTeacher(teacher.getId()));
        return "teacher/dashboard";
    }

    @GetMapping("/internships/{id}")
    public String internshipDetails(@PathVariable Long id, Model model) {
        model.addAttribute("internship", currentUserService.findAllowedInternship(id));
        return "teacher/internship";
    }

    // Les observations sont chargées par JavaScript (CSR)
    @GetMapping("/internships/{id}/observations")
    public String observations(@PathVariable Long id, Model model) {
        model.addAttribute("internship", currentUserService.findAllowedInternship(id));
        return "teacher/observations";
    }

    @PostMapping("/internships/{id}/validate")
    public String validateStep(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        currentUserService.findAllowedInternship(id);
        try {
            internshipService.validateCurrentStep(id);
            redirectAttributes.addFlashAttribute("success", "Étape validée");
        } catch (BusinessException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/teacher/internships/" + id;
    }
}
