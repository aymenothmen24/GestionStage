package com.iit.stages.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.iit.stages.entity.Internship;
import com.iit.stages.entity.InternshipStatus;
import com.iit.stages.entity.InternshipStep;
import com.iit.stages.repository.InternshipRepository;

@Service
public class InternshipService {

    private final InternshipRepository internshipRepository;

    public InternshipService(InternshipRepository internshipRepository) {
        this.internshipRepository = internshipRepository;
    }

    public List<Internship> findAll() {
        return internshipRepository.findAll();
    }

    public List<Internship> findByTeacher(Long teacherId) {
        return internshipRepository.findByStudentTeacherId(teacherId);
    }

    // Optional : un étudiant peut ne pas encore avoir de stage
    public Optional<Internship> findByStudent(Long studentId) {
        return internshipRepository.findByStudentId(studentId);
    }

    public Internship findById(Long id) {
        return internshipRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Stage introuvable"));
    }

    @Transactional
    public Internship create(Internship internship) {
        checkDates(internship);
        if (findByStudent(internship.getStudent().getId()).isPresent()) {
            throw new BusinessException("Cet étudiant a déjà un stage");
        }
        return internshipRepository.save(internship);
    }

    // L'étudiant, le statut et l'avancement ne changent pas ici
    @Transactional
    public Internship update(Long id, Internship newData) {
        checkDates(newData);
        Internship internship = findById(id);
        internship.setTitle(newData.getTitle());
        internship.setDescription(newData.getDescription());
        internship.setStartDate(newData.getStartDate());
        internship.setEndDate(newData.getEndDate());
        internship.setCompany(newData.getCompany());
        return internshipRepository.save(internship);
    }

    @Transactional
    public void delete(Long id) {
        Internship internship = findById(id);
        // L'étudiant est gardé : il ne doit plus pointer vers le stage supprimé
        internship.getStudent().setInternship(null);
        internshipRepository.delete(internship);
    }

    // Utilisé par l'enseignant : fixe le pourcentage d'avancement
    @Transactional
    public Internship declareProgress(Long id, int progress, String note) {
        if (progress < 0 || progress > 100) {
            throw new BusinessException("L'avancement doit être entre 0 et 100");
        }
        Internship internship = findById(id);
        checkNotCompleted(internship);
        internship.setProgress(progress);
        internship.setProgressNote(note);
        internship.setStatus(InternshipStatus.IN_PROGRESS);
        return internshipRepository.save(internship);
    }

    // Utilisé par l'enseignant : passe à l'étape suivante, ou termine le stage
    @Transactional
    public Internship validateCurrentStep(Long id) {
        Internship internship = findById(id);
        checkNotCompleted(internship);

        InternshipStep[] steps = InternshipStep.values();
        int nextPosition = internship.getCurrentStep().ordinal() + 1;
        if (nextPosition < steps.length) {
            internship.setCurrentStep(steps[nextPosition]);
            internship.setStatus(InternshipStatus.IN_PROGRESS);
        } else {
            internship.setStatus(InternshipStatus.COMPLETED);
        }
        return internshipRepository.save(internship);
    }

    // Statistiques de l'administrateur
    public long countAll() {
        return internshipRepository.count();
    }

    public long countByStatus(InternshipStatus status) {
        return internshipRepository.countByStatus(status);
    }

    private void checkDates(Internship internship) {
        if (!internship.getEndDate().isAfter(internship.getStartDate())) {
            throw new BusinessException("La date de fin doit être après la date de début");
        }
    }

    // Utilisé aussi par MeetingService
    void checkNotCompleted(Internship internship) {
        if (internship.getStatus() == InternshipStatus.COMPLETED) {
            throw new BusinessException("Ce stage est déjà terminé");
        }
    }
}
