package com.iit.stages.dto;

/**
 * Utilisateur connecté, pour le front JavaScript.
 * internshipId : seulement pour un étudiant qui a un stage, sinon null.
 * csrfHeader et csrfToken : à renvoyer avec chaque modification.
 */
public record CurrentUserDto(String name, String role, Long internshipId, String csrfHeader, String csrfToken) {
}
