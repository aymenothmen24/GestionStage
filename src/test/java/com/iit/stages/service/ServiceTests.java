package com.iit.stages.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.iit.stages.entity.Company;
import com.iit.stages.entity.Deliverable;
import com.iit.stages.entity.FollowUpMeeting;
import com.iit.stages.entity.Internship;
import com.iit.stages.entity.InternshipStatus;
import com.iit.stages.entity.InternshipStep;
import com.iit.stages.entity.Observation;
import com.iit.stages.entity.Student;
import com.iit.stages.entity.Teacher;

// @Transactional sur un test : les données sont annulées à la fin (rollback)
@SpringBootTest
@Transactional
class ServiceTests {

    @Autowired
    private StudentService studentService;
    @Autowired
    private TeacherService teacherService;
    @Autowired
    private CompanyService companyService;
    @Autowired
    private InternshipService internshipService;
    @Autowired
    private MeetingService meetingService;
    @Autowired
    private ObservationService observationService;
    @Autowired
    private DeliverableService deliverableService;

    private Teacher teacher;
    private Student student;
    private Company company;
    private Internship internship;

    @BeforeEach
    void createData() {
        teacher = new Teacher();
        teacher.setFirstName("Sami");
        teacher.setLastName("Trabelsi");
        teacher.setEmail("enseignant@test.example");
        teacher.setPassword("secret123");
        teacherService.create(teacher);

        student = studentService.create(newStudent("etudiant@test.example"));

        company = new Company();
        company.setName("Entreprise Test");
        companyService.create(company);

        internship = internshipService.create(newInternship(student));
    }

    @Test
    void assignedTeacherSeesStudentAndCannotBeDeleted() {
        studentService.assignTeacher(student.getId(), teacher.getId());

        assertThat(studentService.findByTeacher(teacher.getId())).containsExactly(student);
        assertThat(internshipService.findByTeacher(teacher.getId())).containsExactly(internship);
        assertThatThrownBy(() -> teacherService.delete(teacher.getId())).isInstanceOf(BusinessException.class);
    }

    @Test
    void updatingStudentKeepsTeacher() {
        studentService.assignTeacher(student.getId(), teacher.getId());
        Student newData = newStudent("etudiant@test.example");
        newData.setLastName("Nouveau nom");

        Student updated = studentService.update(student.getId(), newData);

        assertThat(updated.getLastName()).isEqualTo("Nouveau nom");
        assertThat(updated.getTeacher()).isEqualTo(teacher);
    }

    @Test
    void duplicateEmailIsRefused() {
        assertThatThrownBy(() -> studentService.create(newStudent("etudiant@test.example")))
                .isInstanceOf(BusinessException.class);

        Student other = studentService.create(newStudent("autre@test.example"));
        assertThatThrownBy(() -> studentService.update(other.getId(), newStudent("etudiant@test.example")))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void emailCannotBeSharedByTeacherAndStudent() {
        assertThatThrownBy(() -> studentService.create(newStudent("enseignant@test.example")))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void passwordIsEncodedAndKeptWhenFieldIsEmpty() {
        String hash = student.getPassword();
        assertThat(hash).startsWith("$2a$");

        Student newData = newStudent("etudiant@test.example");
        newData.setPassword("");
        assertThat(studentService.update(student.getId(), newData).getPassword()).isEqualTo(hash);

        newData.setPassword("123");
        assertThatThrownBy(() -> studentService.update(student.getId(), newData))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void companyWithInternshipCannotBeDeleted() {
        assertThatThrownBy(() -> companyService.delete(company.getId())).isInstanceOf(BusinessException.class);

        internshipService.delete(internship.getId());
        companyService.delete(company.getId());
        assertThatThrownBy(() -> companyService.findById(company.getId()))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void secondInternshipForSameStudentIsRefused() {
        assertThatThrownBy(() -> internshipService.create(newInternship(student)))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void endDateMustBeAfterStartDate() {
        Internship wrongDates = newInternship(studentService.create(newStudent("autre@test.example")));
        wrongDates.setEndDate(wrongDates.getStartDate());

        assertThatThrownBy(() -> internshipService.create(wrongDates)).isInstanceOf(BusinessException.class);
    }

    @Test
    void declaringProgressStartsInternship() {
        Internship updated = internshipService.declareProgress(internship.getId(), 40, "Maquettes terminées");

        assertThat(updated.getProgress()).isEqualTo(40);
        assertThat(updated.getStatus()).isEqualTo(InternshipStatus.IN_PROGRESS);
        assertThatThrownBy(() -> internshipService.declareProgress(internship.getId(), 101, ""))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void validatingEveryStepCompletesInternship() {
        Long id = internship.getId();
        internshipService.validateCurrentStep(id);
        assertThat(internship.getCurrentStep()).isEqualTo(InternshipStep.DESIGN);

        for (int i = 1; i < InternshipStep.values().length; i++) {
            internshipService.validateCurrentStep(id);
        }
        assertThat(internship.getCurrentStep()).isEqualTo(InternshipStep.DEFENSE);
        assertThat(internship.getStatus()).isEqualTo(InternshipStatus.COMPLETED);
        assertThatThrownBy(() -> internshipService.validateCurrentStep(id)).isInstanceOf(BusinessException.class);
    }

    @Test
    void meetingObservationAndDeliverableAreLinkedToInternship() {
        Long id = internship.getId();
        FollowUpMeeting meeting = new FollowUpMeeting();
        meeting.setSubject("Suivi");
        meeting.setMeetingDate(LocalDateTime.of(2027, 3, 1, 10, 0));
        meetingService.create(id, meeting);

        Observation observation = new Observation();
        observation.setContent("Bon travail");
        observationService.create(id, observation);

        Deliverable deliverable = new Deliverable();
        deliverable.setTitle("Rapport");
        deliverableService.create(id, deliverable);

        assertThat(meetingService.findByInternship(id)).containsExactly(meeting);
        assertThat(observationService.findByInternship(id)).containsExactly(observation);
        assertThat(deliverableService.findByInternship(id)).containsExactly(deliverable);

        meetingService.delete(meeting.getId());
        assertThat(meetingService.findByInternship(id)).isEmpty();
    }

    private Student newStudent(String email) {
        Student newStudent = new Student();
        newStudent.setFirstName("Amine");
        newStudent.setLastName("Ben Ali");
        newStudent.setEmail(email);
        newStudent.setPassword("secret123");
        return newStudent;
    }

    private Internship newInternship(Student internshipStudent) {
        Internship newInternship = new Internship();
        newInternship.setTitle("Application web");
        newInternship.setStartDate(LocalDate.of(2027, 2, 1));
        newInternship.setEndDate(LocalDate.of(2027, 5, 31));
        newInternship.setStudent(internshipStudent);
        newInternship.setCompany(company);
        return newInternship;
    }
}
