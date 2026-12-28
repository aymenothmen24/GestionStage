package com.iit.stages.dto;

import java.time.LocalDate;

import com.iit.stages.entity.Internship;
import com.iit.stages.entity.Student;

/** Informations d'un stage, sans les listes ni les objets liés. */
public record InternshipDto(
        Long id,
        String title,
        String description,
        LocalDate startDate,
        LocalDate endDate,
        String status,
        String currentStep,
        int progress,
        String progressNote,
        String studentName,
        String companyName) {

    public static InternshipDto from(Internship internship) {
        Student student = internship.getStudent();
        return new InternshipDto(
                internship.getId(),
                internship.getTitle(),
                internship.getDescription(),
                internship.getStartDate(),
                internship.getEndDate(),
                internship.getStatus().getLabel(),
                internship.getCurrentStep().getLabel(),
                internship.getProgress(),
                internship.getProgressNote(),
                student.getFirstName() + " " + student.getLastName(),
                internship.getCompany().getName());
    }
}
