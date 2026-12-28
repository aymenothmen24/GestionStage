package com.iit.stages.controller;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.iit.stages.service.CurrentUserService;

// Ajoute le nom de l'utilisateur à toutes les pages de son espace (affiché par layout.html)
@ControllerAdvice(assignableTypes = { AdminController.class, StudentController.class, TeacherController.class,
        InternshipController.class, TeacherSpaceController.class, MeetingController.class,
        StudentSpaceController.class })
public class UserNameAdvice {

    private final CurrentUserService currentUserService;

    public UserNameAdvice(CurrentUserService currentUserService) {
        this.currentUserService = currentUserService;
    }

    @ModelAttribute("userName")
    public String userName() {
        return currentUserService.getDisplayName();
    }
}
