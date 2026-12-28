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

import com.iit.stages.entity.Teacher;
import com.iit.stages.service.BusinessException;
import com.iit.stages.service.TeacherService;

import jakarta.validation.Valid;

/** Gestion des enseignants par l'administrateur. */
@Controller
@RequestMapping("/admin/teachers")
public class TeacherController {

    private final TeacherService teacherService;

    public TeacherController(TeacherService teacherService) {
        this.teacherService = teacherService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("teachers", teacherService.findAll());
        return "admin/teachers/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("teacher", new Teacher());
        return "admin/teachers/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("teacher") Teacher teacher, BindingResult result,
            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "admin/teachers/form";
        }
        try {
            teacherService.create(teacher);
        } catch (BusinessException exception) {
            result.reject("business", exception.getMessage());
            return "admin/teachers/form";
        }
        redirectAttributes.addFlashAttribute("success", "Enseignant ajouté");
        return "redirect:/admin/teachers";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        model.addAttribute("teacher", teacherService.findById(id));
        return "admin/teachers/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("teacher") Teacher teacher,
            BindingResult result, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "admin/teachers/form";
        }
        try {
            teacherService.update(id, teacher);
        } catch (BusinessException exception) {
            result.reject("business", exception.getMessage());
            return "admin/teachers/form";
        }
        redirectAttributes.addFlashAttribute("success", "Enseignant modifié");
        return "redirect:/admin/teachers";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            teacherService.delete(id);
            redirectAttributes.addFlashAttribute("success", "Enseignant supprimé");
        } catch (BusinessException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/admin/teachers";
    }
}
