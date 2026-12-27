package com.iit.stages.service;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.iit.stages.entity.Student;
import com.iit.stages.entity.Teacher;
import com.iit.stages.repository.StudentRepository;
import com.iit.stages.repository.TeacherRepository;

/** Comptes de connexion : administrateur, enseignants et étudiants. */
@Service
public class AccountService implements UserDetailsService {

    private final TeacherRepository teacherRepository;
    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminEmail;
    private final String adminPasswordHash;

    // L'administrateur est défini dans application.properties
    public AccountService(TeacherRepository teacherRepository, StudentRepository studentRepository,
            PasswordEncoder passwordEncoder, @Value("${app.admin.email}") String adminEmail,
            @Value("${app.admin.password}") String adminPassword) {
        this.teacherRepository = teacherRepository;
        this.studentRepository = studentRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminEmail = adminEmail;
        this.adminPasswordHash = passwordEncoder.encode(adminPassword);
    }

    // Appelée par Spring Security à la connexion : trouve le compte et son rôle grâce à l'email
    @Override
    public UserDetails loadUserByUsername(String email) {
        if (adminEmail.equalsIgnoreCase(email)) {
            return createUser(adminEmail, adminPasswordHash, "ADMIN");
        }
        Optional<Teacher> teacher = teacherRepository.findByEmail(email);
        if (teacher.isPresent()) {
            return createUser(teacher.get().getEmail(), teacher.get().getPassword(), "TEACHER");
        }
        Optional<Student> student = studentRepository.findByEmail(email);
        if (student.isPresent()) {
            return createUser(student.get().getEmail(), student.get().getPassword(), "STUDENT");
        }
        throw new UsernameNotFoundException("Compte introuvable");
    }

    // Un email sert à une seule personne, tous rôles confondus. currentEmail est null pour un ajout.
    public void checkEmailIsFree(String email, String currentEmail) {
        if (email.equalsIgnoreCase(currentEmail)) {
            return;
        }
        if (adminEmail.equalsIgnoreCase(email) || teacherRepository.findByEmail(email).isPresent()
                || studentRepository.findByEmail(email).isPresent()) {
            throw new BusinessException("Cet email est déjà utilisé");
        }
    }

    public String encodePassword(String password) {
        if (password == null || password.length() < 6) {
            throw new BusinessException("Le mot de passe doit contenir au moins 6 caractères");
        }
        // Limite de BCrypt : 72 octets
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new BusinessException("Le mot de passe est trop long");
        }
        return passwordEncoder.encode(password);
    }

    private UserDetails createUser(String email, String passwordHash, String role) {
        if (passwordHash == null) {
            throw new UsernameNotFoundException("Ce compte n'a pas encore de mot de passe");
        }
        return User.withUsername(email).password(passwordHash).roles(role).build();
    }
}
