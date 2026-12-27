package com.iit.stages.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.iit.stages.entity.Observation;
import com.iit.stages.repository.ObservationRepository;

@Service
public class ObservationService {

    private final ObservationRepository observationRepository;
    private final InternshipService internshipService;

    public ObservationService(ObservationRepository observationRepository, InternshipService internshipService) {
        this.observationRepository = observationRepository;
        this.internshipService = internshipService;
    }

    public List<Observation> findByInternship(Long internshipId) {
        return observationRepository.findByInternshipIdOrderByIdDesc(internshipId);
    }

    public Observation findById(Long id) {
        return observationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Observation introuvable"));
    }

    @Transactional
    public Observation create(Long internshipId, Observation observation) {
        observation.setInternship(internshipService.findById(internshipId));
        return observationRepository.save(observation);
    }

    @Transactional
    public void delete(Long id) {
        observationRepository.delete(findById(id));
    }
}
