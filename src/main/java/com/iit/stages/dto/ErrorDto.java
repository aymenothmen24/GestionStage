package com.iit.stages.dto;

import java.util.Map;

/**
 * Erreur envoyée au navigateur.
 * fieldErrors contient les erreurs du formulaire (nom du champ -> message) ; il est vide pour les autres erreurs.
 */
public record ErrorDto(String message, Map<String, String> fieldErrors) {

    public ErrorDto(String message) {
        this(message, Map.of());
    }
}
