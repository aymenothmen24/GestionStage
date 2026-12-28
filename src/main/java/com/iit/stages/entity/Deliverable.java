package com.iit.stages.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/** Livrable déposé par l'étudiant. */
@Entity
public class Deliverable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le titre est obligatoire")
    @Size(max = 255, message = "255 caractères maximum")
    private String title;

    @Size(max = 2000, message = "2000 caractères maximum")
    @Column(length = 2000)
    private String description;

    // Lien facultatif, limité à http(s) pour refuser les liens dangereux (ex : javascript:)
    @Pattern(regexp = "^(https?://.*)?$", message = "Le lien doit commencer par http:// ou https://")
    @Size(max = 255, message = "255 caractères maximum")
    private String link;

    private LocalDate submittedAt = LocalDate.now();

    @ManyToOne
    @JoinColumn(name = "internship_id", nullable = false)
    private Internship internship;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getLink() {
        return link;
    }

    public void setLink(String link) {
        this.link = link;
    }

    public LocalDate getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(LocalDate submittedAt) {
        this.submittedAt = submittedAt;
    }

    public Internship getInternship() {
        return internship;
    }

    public void setInternship(Internship internship) {
        this.internship = internship;
    }
}
