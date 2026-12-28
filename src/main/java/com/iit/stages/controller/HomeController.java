package com.iit.stages.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.http.HttpServletRequest;

/** Connexion et redirection vers l'espace de chaque rôle. */
@Controller
public class HomeController {

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/")
    public String home(HttpServletRequest request) {
        if (request.isUserInRole("ADMIN")) {
            return "redirect:/admin";
        }
        if (request.isUserInRole("TEACHER")) {
            return "redirect:/teacher";
        }
        return "redirect:/student";
    }
}
