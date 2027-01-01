package com.iit.stages.service;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.iit.stages.entity.Internship;
import com.iit.stages.entity.Student;
import com.iit.stages.entity.Teacher;
import com.iit.stages.repository.StudentRepository;
import com.iit.stages.repository.TeacherRepository;

/** Donne l'utilisateur connecté et vérifie les stages auxquels il a accès. */
@Service
public class CurrentUserService {

    private final TeacherRepository teacherRepository;
    private final StudentRepository studentRepository;
    private final InternshipService internshipService;

    public CurrentUserService(TeacherRepository teacherRepository, StudentRepository studentRepository,
            InternshipService internshipService) {
        this.teacherRepository = teacherRepository;
        this.studentRepository = studentRepository;
        this.internshipService = internshipService;
    }

    // Si l'administrateur a supprimé le compte ou changé son email, il faut se reconnecter
    public Teacher getCurrentTeacher() {
        return teacherRepository.findByEmail(getAuthentication().getName())
                .orElseThrow(() -> new AccessDeniedException("Ce compte n'existe plus"));
    }

    public Student getCurrentStudent() {
        return studentRepository.findByEmail(getAuthentication().getName())
                .orElseThrow(() -> new AccessDeniedException("Ce compte n'existe plus"));
    }

    // Nom affiché dans la barre du haut
    public String getDisplayName() {
        if (hasRole("TEACHER")) {
            Teacher teacher = getCurrentTeacher();
            return teacher.getFirstName() + " " + teacher.getLastName();
        }
        if (hasRole("STUDENT")) {
            Student student = getCurrentStudent();
            return student.getFirstName() + " " + student.getLastName();
        }
        return "Administration";
    }

    // Rôle utilisé par le front JavaScript pour choisir le menu
    public String getRole() {
        if (hasRole("ADMIN")) {
            return "admin";
        }
        return hasRole("TEACHER") ? "teacher" : "student";
    }

    // Id du stage de l'étudiant connecté. null : autre rôle, ou étudiant sans stage
    public Long getCurrentInternshipId() {
        if (!hasRole("STUDENT")) {
            return null;
        }
        return internshipService.findByStudent(getCurrentStudent().getId()).map(Internship::getId).orElse(null);
    }

    // Renvoie le stage seulement si l'utilisateur connecté a le droit de le voir
    public Internship findAllowedInternship(Long id) {
        Internship internship = internshipService.findById(id);
        checkAccess(internship);
        return internship;
    }

    // Administrateur : tous les stages. Enseignant : ses étudiants. Étudiant : son stage.
    public void checkAccess(Internship internship) {
        if (!hasRole("ADMIN") && !isSupervisor(internship) && !isOwner(internship)) {
            throw new AccessDeniedException("Vous n'avez pas accès à ce stage");
        }
    }

    private boolean isSupervisor(Internship internship) {
        Teacher supervisor = internship.getStudent().getTeacher();
        return hasRole("TEACHER") && supervisor != null
                && supervisor.getId().equals(getCurrentTeacher().getId());
    }

    private boolean isOwner(Internship internship) {
        return hasRole("STUDENT") && internship.getStudent().getId().equals(getCurrentStudent().getId());
    }

    // Spring Security ajoute "ROLE_" devant le nom du rôle
    private boolean hasRole(String role) {
        return getAuthentication().getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_" + role));
    }

    private Authentication getAuthentication() {
        return SecurityContextHolder.getContext().getAuthentication();
    }
}
