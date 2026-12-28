package com.iit.stages.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.iit.stages.entity.Internship;
import com.iit.stages.entity.InternshipStatus;

public interface InternshipRepository extends JpaRepository<Internship, Long> {

    Optional<Internship> findByStudentId(Long studentId);

    boolean existsByCompanyId(Long companyId);

    // Traverse deux relations : stage -> étudiant -> enseignant
    List<Internship> findByStudentTeacherId(Long teacherId);

    // Pour les statistiques de l'administrateur
    long countByStatus(InternshipStatus status);
}
