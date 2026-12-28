package com.iit.stages.entity;

/** Étapes de progression, dans l'ordre. */
public enum InternshipStep {

    ANALYSIS("Analyse"),
    DESIGN("Conception"),
    DEVELOPMENT("Réalisation"),
    REPORT("Rapport"),
    DEFENSE("Soutenance");

    // Texte affiché dans les pages
    private final String label;

    InternshipStep(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
