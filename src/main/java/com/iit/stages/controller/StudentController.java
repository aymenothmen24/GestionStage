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

import com.iit.stages.entity.Student;
import com.iit.stages.service.BusinessException;
import com.iit.stages.service.StudentService;

import jakarta.validation.Valid;

/** Gestion des étudiants par l'administrateur. */
@Controller
@RequestMapping("/admin/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("students", studentService.findAll());
        return "admin/students/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("student", new Student());
        return "admin/students/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("student") Student student, BindingResult result,
            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "admin/students/form";
        }
        try {
            studentService.create(student);
        } catch (BusinessException exception) {
            result.reject("business", exception.getMessage());
            return "admin/students/form";
        }
        redirectAttributes.addFlashAttribute("success", "Étudiant ajouté");
        return "redirect:/admin/students";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        model.addAttribute("student", studentService.findById(id));
        return "admin/students/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("student") Student student,
            BindingResult result, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "admin/students/form";
        }
        try {
            studentService.update(id, student);
        } catch (BusinessException exception) {
            result.reject("business", exception.getMessage());
            return "admin/students/form";
        }
        redirectAttributes.addFlashAttribute("success", "Étudiant modifié");
        return "redirect:/admin/students";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        studentService.delete(id);
        redirectAttributes.addFlashAttribute("success", "Étudiant supprimé");
        return "redirect:/admin/students";
    }
}
