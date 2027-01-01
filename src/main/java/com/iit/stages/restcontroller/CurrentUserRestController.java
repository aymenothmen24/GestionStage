package com.iit.stages.restcontroller;

import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.iit.stages.dto.CurrentUserDto;
import com.iit.stages.service.CurrentUserService;

/** Donne au front JavaScript ce que Thymeleaf écrit directement dans ses pages. */
@RestController
@RequestMapping("/api/me")
public class CurrentUserRestController {

    private final CurrentUserService currentUserService;

    public CurrentUserRestController(CurrentUserService currentUserService) {
        this.currentUserService = currentUserService;
    }

    @GetMapping
    public CurrentUserDto getCurrentUser(CsrfToken csrfToken) {
        return new CurrentUserDto(
                currentUserService.getDisplayName(),
                currentUserService.getRole(),
                currentUserService.getCurrentInternshipId(),
                csrfToken.getHeaderName(),
                csrfToken.getToken());
    }
}
