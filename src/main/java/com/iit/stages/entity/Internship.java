package com.iit.stages.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Stage d'un étudiant dans une entreprise. */
@Entity
public class Internship {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le sujet est obligatoire")
    @Size(max = 255, message = "255 caractères maximum")
    private String title;

    @Size(max = 2000, message = "2000 caractères maximum")
    @Column(length = 2000)
    private String description;

    @NotNull(message = "La date de début est obligatoire")
    private LocalDate startDate;

    @NotNull(message = "La date de fin est obligatoire")
    private LocalDate endDate;

    // STRING : on enregistre le nom de la valeur (ex : PLANNED), plus lisible qu'un numéro
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "varchar(20)")
    private InternshipStatus status = InternshipStatus.PLANNED;

    // Étape en cours : elle avance quand l'enseignant la valide
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "varchar(20)")
    private InternshipStep currentStep = InternshipStep.ANALYSIS;

    // Avancement fixé par l'enseignant encadrant, en pourcentage
    @Min(value = 0, message = "Le minimum est 0")
    @Max(value = 100, message = "Le maximum est 100")
    private int progress;

    @Size(max = 2000, message = "2000 caractères maximum")
    @Column(length = 2000)
    private String progressNote;

    // Un étudiant a un seul stage
    @NotNull(message = "L'étudiant est obligatoire")
    @OneToOne
    @JoinColumn(name = "student_id", nullable = false, unique = true)
    private Student student;

    @NotNull(message = "L'entreprise est obligatoire")
    @ManyToOne
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    // Ces éléments n'existent pas sans le stage : ils sont supprimés avec lui
    @OneToMany(mappedBy = "internship", cascade = CascadeType.REMOVE)
    private List<FollowUpMeeting> meetings = new ArrayList<>();

    @OneToMany(mappedBy = "internship", cascade = CascadeType.REMOVE)
    private List<Observation> observations = new ArrayList<>();

    @OneToMany(mappedBy = "internship", cascade = CascadeType.REMOVE)
    private List<Deliverable> deliverables = new ArrayList<>();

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

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public InternshipStatus getStatus() {
        return status;
    }

    public void setStatus(InternshipStatus status) {
        this.status = status;
    }

    public InternshipStep getCurrentStep() {
        return currentStep;
    }

    public void setCurrentStep(InternshipStep currentStep) {
        this.currentStep = currentStep;
    }

    public int getProgress() {
        return progress;
    }

    public void setProgress(int progress) {
        this.progress = progress;
    }

    public String getProgressNote() {
        return progressNote;
    }

    public void setProgressNote(String progressNote) {
        this.progressNote = progressNote;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public Company getCompany() {
        return company;
    }

    public void setCompany(Company company) {
        this.company = company;
    }

    public List<FollowUpMeeting> getMeetings() {
        return meetings;
    }

    public void setMeetings(List<FollowUpMeeting> meetings) {
        this.meetings = meetings;
    }

    public List<Observation> getObservations() {
        return observations;
    }

    public void setObservations(List<Observation> observations) {
        this.observations = observations;
    }

    public List<Deliverable> getDeliverables() {
        return deliverables;
    }

    public void setDeliverables(List<Deliverable> deliverables) {
        this.deliverables = deliverables;
    }
}
