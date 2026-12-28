package com.iit.stages.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import com.iit.stages.entity.Company;
import com.iit.stages.entity.Deliverable;
import com.iit.stages.entity.FollowUpMeeting;
import com.iit.stages.entity.Internship;
import com.iit.stages.entity.InternshipStatus;
import com.iit.stages.entity.Observation;
import com.iit.stages.entity.Student;
import com.iit.stages.entity.Teacher;

// Les données créées ici sont annulées après chaque test (rollback)
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class RepositoryTests {

    @Autowired
    private StudentRepository studentRepository;
    @Autowired
    private TeacherRepository teacherRepository;
    @Autowired
    private CompanyRepository companyRepository;
    @Autowired
    private InternshipRepository internshipRepository;
    @Autowired
    private FollowUpMeetingRepository meetingRepository;
    @Autowired
    private ObservationRepository observationRepository;
    @Autowired
    private DeliverableRepository deliverableRepository;

    private Teacher teacher;
    private Teacher otherTeacher;
    private Student student;
    private Company company;
    private Internship internship;

    @BeforeEach
    void createData() {
        teacher = saveTeacher("enseignant1@test.example");
        otherTeacher = saveTeacher("enseignant2@test.example");
        student = saveStudent("etudiant1@test.example", teacher);
        saveStudent("etudiant2@test.example", otherTeacher);

        company = new Company();
        company.setName("Entreprise Test");
        companyRepository.save(company);

        internship = new Internship();
        internship.setTitle("Application web");
        internship.setStartDate(LocalDate.of(2027, 2, 1));
        internship.setEndDate(LocalDate.of(2027, 5, 31));
        internship.setStudent(student);
        internship.setCompany(company);
        internshipRepository.save(internship);
    }

    @Test
    void crudOnCompany() {
        company.setName("Nouveau nom");
        companyRepository.saveAndFlush(company);
        assertThat(companyRepository.findById(company.getId()).orElseThrow().getName()).isEqualTo("Nouveau nom");

        Company toDelete = new Company();
        toDelete.setName("À supprimer");
        companyRepository.saveAndFlush(toDelete);
        companyRepository.delete(toDelete);
        companyRepository.flush();
        assertThat(companyRepository.existsById(toDelete.getId())).isFalse();
    }

    @Test
    void teacherFindsOnlyAssignedStudentsAndInternships() {
        assertThat(studentRepository.findByTeacherId(teacher.getId())).containsExactly(student);
        assertThat(internshipRepository.findByStudentTeacherId(teacher.getId())).containsExactly(internship);
        assertThat(internshipRepository.findByStudentTeacherId(otherTeacher.getId())).isEmpty();
    }

    @Test
    void findByEmail() {
        assertThat(studentRepository.findByEmail("etudiant1@test.example")).contains(student);
        assertThat(teacherRepository.findByEmail("enseignant1@test.example")).contains(teacher);
        assertThat(studentRepository.findByEmail("inconnu@test.example")).isEmpty();
    }

    @Test
    void findInternshipByStudentAndCountByStatus() {
        assertThat(internshipRepository.findByStudentId(student.getId())).contains(internship);

        // On compare avant/après, car la base peut déjà contenir d'autres stages
        long before = internshipRepository.countByStatus(InternshipStatus.COMPLETED);
        internship.setStatus(InternshipStatus.COMPLETED);
        internshipRepository.saveAndFlush(internship);
        assertThat(internshipRepository.countByStatus(InternshipStatus.COMPLETED)).isEqualTo(before + 1);
    }

    @Test
    void followUpIsSortedFromNewestToOldest() {
        FollowUpMeeting recent = saveMeeting(LocalDateTime.of(2027, 3, 10, 10, 0));
        FollowUpMeeting old = saveMeeting(LocalDateTime.of(2027, 2, 10, 10, 0));
        Observation firstObservation = saveObservation("Première");
        Observation lastObservation = saveObservation("Dernière");
        Deliverable firstDeliverable = saveDeliverable("Version 1");
        Deliverable lastDeliverable = saveDeliverable("Version 2");

        Long id = internship.getId();
        assertThat(meetingRepository.findByInternshipIdOrderByMeetingDateDesc(id)).containsExactly(recent, old);
        assertThat(observationRepository.findByInternshipIdOrderByIdDesc(id))
                .containsExactly(lastObservation, firstObservation);
        assertThat(deliverableRepository.findByInternshipIdOrderByIdDesc(id))
                .containsExactly(lastDeliverable, firstDeliverable);
    }

    private Teacher saveTeacher(String email) {
        Teacher newTeacher = new Teacher();
        newTeacher.setFirstName("Sami");
        newTeacher.setLastName("Trabelsi");
        newTeacher.setEmail(email);
        return teacherRepository.save(newTeacher);
    }

    private Student saveStudent(String email, Teacher assignedTeacher) {
        Student newStudent = new Student();
        newStudent.setFirstName("Amine");
        newStudent.setLastName("Ben Ali");
        newStudent.setEmail(email);
        newStudent.setTeacher(assignedTeacher);
        return studentRepository.save(newStudent);
    }

    private FollowUpMeeting saveMeeting(LocalDateTime date) {
        FollowUpMeeting meeting = new FollowUpMeeting();
        meeting.setSubject("Suivi");
        meeting.setMeetingDate(date);
        meeting.setInternship(internship);
        return meetingRepository.save(meeting);
    }

    private Observation saveObservation(String content) {
        Observation observation = new Observation();
        observation.setContent(content);
        observation.setInternship(internship);
        return observationRepository.save(observation);
    }

    private Deliverable saveDeliverable(String title) {
        Deliverable deliverable = new Deliverable();
        deliverable.setTitle(title);
        deliverable.setInternship(internship);
        return deliverableRepository.save(deliverable);
    }
}
