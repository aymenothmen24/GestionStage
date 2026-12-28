package com.iit.stages.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.iit.stages.entity.Deliverable;
import com.iit.stages.repository.DeliverableRepository;

@Service
public class DeliverableService {

    private final DeliverableRepository deliverableRepository;
    private final InternshipService internshipService;

    public DeliverableService(DeliverableRepository deliverableRepository, InternshipService internshipService) {
        this.deliverableRepository = deliverableRepository;
        this.internshipService = internshipService;
    }

    public List<Deliverable> findByInternship(Long internshipId) {
        return deliverableRepository.findByInternshipIdOrderByIdDesc(internshipId);
    }

    public Deliverable findById(Long id) {
        return deliverableRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Livrable introuvable"));
    }

    @Transactional
    public Deliverable create(Long internshipId, Deliverable deliverable) {
        deliverable.setInternship(internshipService.findById(internshipId));
        return deliverableRepository.save(deliverable);
    }

    @Transactional
    public void delete(Long id) {
        deliverableRepository.delete(findById(id));
    }
}
