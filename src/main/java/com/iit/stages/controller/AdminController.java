package com.iit.stages.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.iit.stages.service.CompanyService;
import com.iit.stages.service.StudentService;
import com.iit.stages.service.TeacherService;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final StudentService studentService;
    private final TeacherService teacherService;
    private final CompanyService companyService;

    public AdminController(StudentService studentService, TeacherService teacherService,
            CompanyService companyService) {
        this.studentService = studentService;
        this.teacherService = teacherService;
        this.companyService = companyService;
    }

    // Les statistiques des stages sont chargées par JavaScript (CSR)
    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("studentCount", studentService.findAll().size());
        model.addAttribute("teacherCount", teacherService.findAll().size());
        model.addAttribute("companyCount", companyService.findAll().size());
        return "admin/dashboard";
    }

    // Page presque vide : la liste est chargée par JavaScript (CSR)
    @GetMapping("/companies")
    public String companies() {
        return "admin/companies";
    }

    @GetMapping("/assignments")
    public String assignments(Model model) {
        model.addAttribute("students", studentService.findAll());
        model.addAttribute("teachers", teacherService.findAll());
        return "admin/assignments";
    }

    @PostMapping("/assignments")
    public String assignTeacher(@RequestParam Long studentId, @RequestParam Long teacherId,
            RedirectAttributes redirectAttributes) {
        studentService.assignTeacher(studentId, teacherId);
        redirectAttributes.addFlashAttribute("success", "Enseignant affecté");
        return "redirect:/admin/assignments";
    }
}
