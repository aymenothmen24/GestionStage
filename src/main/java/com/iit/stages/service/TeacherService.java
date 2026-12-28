package com.iit.stages.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.iit.stages.entity.Teacher;
import com.iit.stages.repository.StudentRepository;
import com.iit.stages.repository.TeacherRepository;

@Service
public class TeacherService {

    private final TeacherRepository teacherRepository;
    private final StudentRepository studentRepository;
    private final AccountService accountService;

    public TeacherService(TeacherRepository teacherRepository, StudentRepository studentRepository,
            AccountService accountService) {
        this.teacherRepository = teacherRepository;
        this.studentRepository = studentRepository;
        this.accountService = accountService;
    }

    public List<Teacher> findAll() {
        return teacherRepository.findAll();
    }

    public Teacher findById(Long id) {
        return teacherRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Enseignant introuvable"));
    }

    @Transactional
    public Teacher create(Teacher teacher) {
        accountService.checkEmailIsFree(teacher.getEmail(), null);
        teacher.setPassword(accountService.encodePassword(teacher.getPassword()));
        return teacherRepository.save(teacher);
    }

    @Transactional
    public Teacher update(Long id, Teacher newData) {
        Teacher teacher = findById(id);
        accountService.checkEmailIsFree(newData.getEmail(), teacher.getEmail());
        teacher.setFirstName(newData.getFirstName());
        teacher.setLastName(newData.getLastName());
        teacher.setEmail(newData.getEmail());
        teacher.setPhone(newData.getPhone());
        teacher.setSpecialty(newData.getSpecialty());
        // Champ vide : on garde l'ancien mot de passe
        if (newData.getPassword() != null && !newData.getPassword().isEmpty()) {
            teacher.setPassword(accountService.encodePassword(newData.getPassword()));
        }
        return teacherRepository.save(teacher);
    }

    @Transactional
    public void delete(Long id) {
        Teacher teacher = findById(id);
        if (studentRepository.existsByTeacherId(id)) {
            throw new BusinessException("Impossible de supprimer cet enseignant : il encadre encore des étudiants");
        }
        teacherRepository.delete(teacher);
    }
}
