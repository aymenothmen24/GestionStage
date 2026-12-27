package com.iit.stages.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.iit.stages.entity.Observation;

public interface ObservationRepository extends JpaRepository<Observation, Long> {

    // Dernières observations en premier
    List<Observation> findByInternshipIdOrderByIdDesc(Long internshipId);
}
