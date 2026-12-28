package com.iit.stages.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.iit.stages.entity.Internship;
import com.iit.stages.service.BusinessException;
import com.iit.stages.service.CompanyService;
import com.iit.stages.service.InternshipService;
import com.iit.stages.service.StudentService;

import jakarta.validation.Valid;

/** Gestion des stages par l'administrateur. */
@Controller
@RequestMapping("/admin/internships")
public class InternshipController {

    private final InternshipService internshipService;
    private final StudentService studentService;
    private final CompanyService companyService;

    public InternshipController(InternshipService internshipService, StudentService studentService,
            CompanyService companyService) {
        this.internshipService = internshipService;
        this.studentService = studentService;
        this.companyService = companyService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("internships", internshipService.findAll());
        return "admin/internships/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("internship", new Internship());
        return showForm(model);
    }

    // Le formulaire envoie l'id de l'étudiant et de l'entreprise : Spring retrouve les entités
    @PostMapping
    public String create(@Valid @ModelAttribute("internship") Internship internship, BindingResult result,
            Model model, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return showForm(model);
        }
        try {
            internshipService.create(internship);
        } catch (BusinessException exception) {
            result.reject("business", exception.getMessage());
            return showForm(model);
        }
        redirectAttributes.addFlashAttribute("success", "Stage ajouté");
        return "redirect:/admin/internships";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        model.addAttribute("internship", internshipService.findById(id));
        return showForm(model);
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("internship") Internship internship,
            BindingResult result, Model model, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return showForm(model);
        }
        try {
            internshipService.update(id, internship);
        } catch (BusinessException exception) {
            result.reject("business", exception.getMessage());
            return showForm(model);
        }
        redirectAttributes.addFlashAttribute("success", "Stage modifié");
        return "redirect:/admin/internships";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        internshipService.delete(id);
        redirectAttributes.addFlashAttribute("success", "Stage supprimé");
        return "redirect:/admin/internships";
    }

    // Ajoute les listes déroulantes du formulaire
    private String showForm(Model model) {
        model.addAttribute("students", studentService.findWithoutInternship());
        model.addAttribute("companies", companyService.findAll());
        return "admin/internships/form";
    }
}
