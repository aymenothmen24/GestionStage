package com.iit.stages.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.iit.stages.entity.Student;
import com.iit.stages.repository.StudentRepository;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final TeacherService teacherService;
    private final AccountService accountService;

    public StudentService(StudentRepository studentRepository, TeacherService teacherService,
            AccountService accountService) {
        this.studentRepository = studentRepository;
        this.teacherService = teacherService;
        this.accountService = accountService;
    }

    public List<Student> findAll() {
        return studentRepository.findAll();
    }

    public List<Student> findByTeacher(Long teacherId) {
        return studentRepository.findByTeacherId(teacherId);
    }

    public List<Student> findWithoutInternship() {
        return studentRepository.findByInternshipIsNull();
    }

    public Student findById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Étudiant introuvable"));
    }

    @Transactional
    public Student create(Student student) {
        accountService.checkEmailIsFree(student.getEmail(), null);
        student.setPassword(accountService.encodePassword(student.getPassword()));
        return studentRepository.save(student);
    }

    // L'enseignant n'est pas modifié ici : on utilise assignTeacher
    @Transactional
    public Student update(Long id, Student newData) {
        Student student = findById(id);
        accountService.checkEmailIsFree(newData.getEmail(), student.getEmail());
        student.setFirstName(newData.getFirstName());
        student.setLastName(newData.getLastName());
        student.setEmail(newData.getEmail());
        student.setPhone(newData.getPhone());
        student.setProgram(newData.getProgram());
        // Champ vide : on garde l'ancien mot de passe
        if (newData.getPassword() != null && !newData.getPassword().isEmpty()) {
            student.setPassword(accountService.encodePassword(newData.getPassword()));
        }
        return studentRepository.save(student);
    }

    // Le stage de l'étudiant est supprimé avec lui (cascade dans l'entité Student)
    @Transactional
    public void delete(Long id) {
        studentRepository.delete(findById(id));
    }

    @Transactional
    public Student assignTeacher(Long studentId, Long teacherId) {
        Student student = findById(studentId);
        student.setTeacher(teacherService.findById(teacherId));
        return studentRepository.save(student);
    }
}
