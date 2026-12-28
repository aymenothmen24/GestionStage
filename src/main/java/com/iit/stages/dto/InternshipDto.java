package com.iit.stages.dto;

import java.time.LocalDate;

import com.iit.stages.entity.Internship;
import com.iit.stages.entity.InternshipStatus;
import com.iit.stages.entity.InternshipStep;
import com.iit.stages.entity.Teacher;

/** Stage envoyé au navigateur. Les objets liés sont remplacés par leur nom. */
public record InternshipDto(
        Long id,
        String title,
        String description,
        LocalDate startDate,
        LocalDate endDate,
        InternshipStatus status,
        String statusLabel,
        InternshipStep currentStep,
        String currentStepLabel,
        int progress,
        String progressNote,
        String studentName,
        String teacherName,
        String companyName) {

    public static InternshipDto fromEntity(Internship internship) {
        // L'étudiant peut ne pas encore avoir d'encadrant
        Teacher teacher = internship.getStudent().getTeacher();
        String teacherName = teacher == null ? null : teacher.getFirstName() + " " + teacher.getLastName();

        return new InternshipDto(
                internship.getId(),
                internship.getTitle(),
                internship.getDescription(),
                internship.getStartDate(),
                internship.getEndDate(),
                internship.getStatus(),
                internship.getStatus().getLabel(),
                internship.getCurrentStep(),
                internship.getCurrentStep().getLabel(),
                internship.getProgress(),
                internship.getProgressNote(),
                internship.getStudent().getFirstName() + " " + internship.getStudent().getLastName(),
                teacherName,
                internship.getCompany().getName());
    }
}
