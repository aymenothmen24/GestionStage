package com.iit.stages.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Étudiant stagiaire. */
@Entity
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le prénom est obligatoire")
    @Size(max = 255, message = "255 caractères maximum")
    private String firstName;

    @NotBlank(message = "Le nom est obligatoire")
    @Size(max = 255, message = "255 caractères maximum")
    private String lastName;

    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "L'email n'est pas valide")
    @Column(unique = true)
    @Size(max = 255, message = "255 caractères maximum")
    private String email;

    @Size(max = 255, message = "255 caractères maximum")
    private String phone;

    // Mot de passe transformé par BCrypt, jamais en clair dans la base
    private String password;

    // Filière de l'étudiant (ex : Génie logiciel)
    @Size(max = 255, message = "255 caractères maximum")
    private String program;

    // Enseignant encadrant : vide tant que l'administrateur ne l'a pas affecté
    @ManyToOne
    @JoinColumn(name = "teacher_id")
    private Teacher teacher;

    // Supprimer un étudiant supprime aussi son stage
    @OneToOne(mappedBy = "student", cascade = CascadeType.REMOVE)
    private Internship internship;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getProgram() {
        return program;
    }

    public void setProgram(String program) {
        this.program = program;
    }

    public Teacher getTeacher() {
        return teacher;
    }

    public void setTeacher(Teacher teacher) {
        this.teacher = teacher;
    }

    public Internship getInternship() {
        return internship;
    }

    public void setInternship(Internship internship) {
        this.internship = internship;
    }
}
