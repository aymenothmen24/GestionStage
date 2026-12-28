package com.iit.stages.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.iit.stages.entity.Student;

public interface StudentRepository extends JpaRepository<Student, Long> {

    // Étudiants affectés à un enseignant
    List<Student> findByTeacherId(Long teacherId);

    boolean existsByTeacherId(Long teacherId);

    // Étudiants qui n'ont pas encore de stage
    List<Student> findByInternshipIsNull();

    // Optional : l'étudiant peut ne pas exister
    Optional<Student> findByEmail(String email);
}
