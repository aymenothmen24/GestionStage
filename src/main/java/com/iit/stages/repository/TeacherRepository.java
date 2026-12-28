package com.iit.stages.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.iit.stages.entity.Teacher;

public interface TeacherRepository extends JpaRepository<Teacher, Long> {

    Optional<Teacher> findByEmail(String email);
}
