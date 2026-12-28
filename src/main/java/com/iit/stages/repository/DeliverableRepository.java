package com.iit.stages.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.iit.stages.entity.Deliverable;

public interface DeliverableRepository extends JpaRepository<Deliverable, Long> {

    // Derniers livrables en premier
    List<Deliverable> findByInternshipIdOrderByIdDesc(Long internshipId);
}
