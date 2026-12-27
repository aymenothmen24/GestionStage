package com.iit.stages.entity;

/** État général d'un stage. */
public enum InternshipStatus {

    PLANNED("Planifié"),
    IN_PROGRESS("En cours"),
    COMPLETED("Terminé");

    // Texte affiché dans les pages
    private final String label;

    InternshipStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
