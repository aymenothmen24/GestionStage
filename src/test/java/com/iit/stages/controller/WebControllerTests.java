package com.iit.stages.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.iit.stages.entity.Company;
import com.iit.stages.entity.FollowUpMeeting;
import com.iit.stages.entity.Internship;
import com.iit.stages.entity.InternshipStep;
import com.iit.stages.entity.Observation;
import com.iit.stages.entity.Student;
import com.iit.stages.entity.Teacher;
import com.iit.stages.service.CompanyService;
import com.iit.stages.service.InternshipService;
import com.iit.stages.service.MeetingService;
import com.iit.stages.service.ObservationService;
import com.iit.stages.service.StudentService;
import com.iit.stages.service.TeacherService;

// Les pages Thymeleaf sont vraiment générées : une erreur dans un fichier HTML fait échouer le test
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@WithMockUser(roles = "ADMIN") // utilisateur connecté par défaut dans ces tests
class WebControllerTests {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private TeacherService teacherService;
    @Autowired
    private StudentService studentService;
    @Autowired
    private CompanyService companyService;
    @Autowired
    private InternshipService internshipService;
    @Autowired
    private MeetingService meetingService;
    @Autowired
    private ObservationService observationService;
    @Autowired
    private EntityManager entityManager;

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

        student = saveStudent("etudiant@test.example");
        studentService.assignTeacher(student.getId(), teacher.getId());

        company = new Company();
        company.setName("Entreprise Test");
        companyService.create(company);

        internship = new Internship();
        internship.setTitle("Application web");
        internship.setStartDate(LocalDate.of(2027, 2, 1));
        internship.setEndDate(LocalDate.of(2027, 5, 31));
        internship.setStudent(student);
        internship.setCompany(company);
        internshipService.create(internship);
    }

    @Test
    void adminPagesAreAvailable() throws Exception {
        checkPage("/admin", "admin/dashboard");
        checkPage("/admin/students", "admin/students/list");
        checkPage("/admin/students/new", "admin/students/form");
        checkPage("/admin/students/" + student.getId() + "/edit", "admin/students/form");
        checkPage("/admin/teachers", "admin/teachers/list");
        checkPage("/admin/teachers/new", "admin/teachers/form");
        checkPage("/admin/teachers/" + teacher.getId() + "/edit", "admin/teachers/form");
        checkPage("/admin/internships", "admin/internships/list");
        checkPage("/admin/internships/new", "admin/internships/form");
        checkPage("/admin/internships/" + internship.getId() + "/edit", "admin/internships/form");
        checkPage("/admin/assignments", "admin/assignments");
    }

    @Test
    @WithMockUser(username = "enseignant@test.example", roles = "TEACHER")
    void teacherPagesAreAvailable() throws Exception {
        String internshipUrl = "/teacher/internships/" + internship.getId();
        checkPage("/teacher", "teacher/dashboard");
        checkPage(internshipUrl, "teacher/internship");
        checkPage(internshipUrl + "/meetings", "teacher/meetings");
    }

    @Test
    @WithMockUser(username = "etudiant@test.example", roles = "STUDENT")
    void studentPagesAreAvailable() throws Exception {
        checkPage("/student", "student/dashboard");
        checkPage("/student/progress", "student/progress");
        checkPage("/student/observations", "student/observations");
    }

    @Test
    void createStudent() throws Exception {
        mockMvc.perform(post("/admin/students").with(csrf()).param("firstName", "Lina").param("lastName", "Gharbi")
                .param("email", "lina@test.example").param("password", "secret123"))
                .andExpect(redirectedUrl("/admin/students"))
                .andExpect(flash().attributeExists("success"));

        assertThat(studentService.findAll()).anyMatch(s -> s.getEmail().equals("lina@test.example"));
    }

    @Test
    void invalidStudentFormIsShownAgain() throws Exception {
        mockMvc.perform(post("/admin/students").with(csrf()).param("firstName", "").param("lastName", "Gharbi")
                .param("email", "pas-un-email"))
                .andExpect(view().name("admin/students/form"))
                .andExpect(model().attributeHasFieldErrors("student", "firstName", "email"));

        // Email déjà utilisé : erreur métier
        mockMvc.perform(post("/admin/students").with(csrf()).param("firstName", "Lina").param("lastName", "Gharbi")
                .param("email", "etudiant@test.example").param("password", "secret123"))
                .andExpect(view().name("admin/students/form"))
                .andExpect(model().attributeHasErrors("student"));
    }

    @Test
    void teacherWithStudentsCannotBeDeleted() throws Exception {
        mockMvc.perform(post("/admin/teachers/" + teacher.getId() + "/delete").with(csrf()))
                .andExpect(redirectedUrl("/admin/teachers"))
                .andExpect(flash().attributeExists("error"));
    }

    @Test
    void createInternshipFromIds() throws Exception {
        Student newStudent = saveStudent("autre@test.example");

        mockMvc.perform(post("/admin/internships").with(csrf()).param("title", "Application mobile")
                .param("startDate", "2027-02-01").param("endDate", "2027-06-30")
                .param("student", newStudent.getId().toString())
                .param("company", company.getId().toString()))
                .andExpect(redirectedUrl("/admin/internships"));

        assertThat(internshipService.findByStudent(newStudent.getId()).orElseThrow().getCompany())
                .isEqualTo(company);
    }

    @Test
    void internshipWithoutStudentIsRefused() throws Exception {
        mockMvc.perform(post("/admin/internships").with(csrf()).param("title", "Sans étudiant")
                .param("startDate", "2027-02-01").param("endDate", "2027-06-30").param("student", ""))
                .andExpect(view().name("admin/internships/form"))
                .andExpect(model().attributeHasFieldErrors("internship", "student", "company"));
    }

    @Test
    void assignTeacher() throws Exception {
        Student newStudent = saveStudent("autre@test.example");

        mockMvc.perform(post("/admin/assignments").with(csrf()).param("studentId", newStudent.getId().toString())
                .param("teacherId", teacher.getId().toString()))
                .andExpect(redirectedUrl("/admin/assignments"));

        assertThat(studentService.findById(newStudent.getId()).getTeacher()).isEqualTo(teacher);
    }

    @Test
    void deleteInternshipKeepsStudent() throws Exception {
        // Vide la mémoire d'Hibernate : le stage est relu en base, comme dans une vraie requête
        entityManager.flush();
        entityManager.clear();

        mockMvc.perform(post("/admin/internships/" + internship.getId() + "/delete").with(csrf()))
                .andExpect(redirectedUrl("/admin/internships"));
        entityManager.flush();
        entityManager.clear();

        assertThat(internshipService.findByStudent(student.getId())).isEmpty();
        assertThat(studentService.findById(student.getId()).getInternship()).isNull();
    }

    @Test
    @WithMockUser(username = "enseignant@test.example", roles = "TEACHER")
    void createUpdateAndDeleteMeeting() throws Exception {
        String listUrl = "/teacher/internships/" + internship.getId() + "/meetings";
        mockMvc.perform(post(listUrl).with(csrf()).param("subject", "Point 1").param("meetingDate", "2027-03-01T10:00"))
                .andExpect(redirectedUrl(listUrl));
        FollowUpMeeting meeting = meetingService.findByInternship(internship.getId()).get(0);
        String meetingUrl = "/teacher/meetings/" + meeting.getId();

        checkPage(meetingUrl + "/edit", "teacher/meeting-form");
        mockMvc.perform(post(meetingUrl).with(csrf()).param("subject", "Point modifié").param("meetingDate", "2027-03-02T10:00"))
                .andExpect(redirectedUrl(listUrl));
        assertThat(meetingService.findById(meeting.getId()).getSubject()).isEqualTo("Point modifié");

        mockMvc.perform(post(meetingUrl + "/delete").with(csrf())).andExpect(redirectedUrl(listUrl));
        assertThat(meetingService.findByInternship(internship.getId())).isEmpty();
    }

    @Test
    @WithMockUser(username = "enseignant@test.example", roles = "TEACHER")
    void cannotAddMeetingToCompletedInternship() throws Exception {
        for (int i = 0; i < InternshipStep.values().length; i++) {
            internshipService.validateCurrentStep(internship.getId());
        }
        String listUrl = "/teacher/internships/" + internship.getId() + "/meetings";
        mockMvc.perform(post(listUrl).with(csrf()).param("subject", "Point 1").param("meetingDate", "2027-06-01T10:00"))
                .andExpect(view().name("teacher/meetings"))
                .andExpect(model().attribute("error", "Ce stage est déjà terminé"));
        assertThat(meetingService.findByInternship(internship.getId())).isEmpty();
    }

    @Test
    @WithMockUser(username = "enseignant@test.example", roles = "TEACHER")
    void meetingFormCannotOverwriteAnotherMeeting() throws Exception {
        String listUrl = "/teacher/internships/" + internship.getId() + "/meetings";
        mockMvc.perform(post(listUrl).with(csrf()).param("subject", "Point 1").param("meetingDate", "2027-03-01T10:00"));
        Long existingId = meetingService.findByInternship(internship.getId()).get(0).getId();

        mockMvc.perform(post(listUrl).with(csrf()).param("id", existingId.toString())
                .param("subject", "Point 2").param("meetingDate", "2027-03-02T10:00"));

        List<FollowUpMeeting> meetings = meetingService.findByInternship(internship.getId());
        assertThat(meetings).hasSize(2);
        assertThat(meetingService.findById(existingId).getSubject()).isEqualTo("Point 1");
    }

    @Test
    @WithMockUser(username = "enseignant@test.example", roles = "TEACHER")
    void validateStep() throws Exception {
        String url = "/teacher/internships/" + internship.getId();
        mockMvc.perform(post(url + "/validate").with(csrf())).andExpect(redirectedUrl(url));
        assertThat(internshipService.findById(internship.getId()).getCurrentStep()).isEqualTo(InternshipStep.DESIGN);
    }

    @Test
    @WithMockUser(username = "autre@test.example", roles = "STUDENT")
    void studentWithoutInternshipReturnsToDashboard() throws Exception {
        saveStudent("autre@test.example");

        mockMvc.perform(get("/student")).andExpect(status().isOk())
                .andExpect(model().attributeDoesNotExist("internship"));
        mockMvc.perform(get("/student/progress")).andExpect(redirectedUrl("/student"));
        mockMvc.perform(get("/student/observations")).andExpect(redirectedUrl("/student"));
    }

    @Test
    void unknownStudentShowsErrorPage() throws Exception {
        mockMvc.perform(get("/admin/students/999999999/edit"))
                .andExpect(status().isNotFound())
                .andExpect(view().name("error/404"));
    }

    @Test
    void editFormsKeepSavedValuesAndUrl() throws Exception {
        // L'entreprise du stage est déjà sélectionnée dans la liste
        String companyOption = "<option value=\"" + company.getId() + "\" selected=\"selected\">Entreprise Test";
        mockMvc.perform(get("/admin/internships/" + internship.getId() + "/edit"))
                .andExpect(content().string(containsString(companyOption)))
                .andExpect(content().string(containsString("value=\"2027-02-01\"")));

        // Après une erreur, le formulaire modifie toujours le même étudiant
        String url = "/admin/students/" + student.getId();
        mockMvc.perform(post(url).with(csrf()).param("firstName", "").param("lastName", "X").param("email", "x@test.example"))
                .andExpect(content().string(containsString("action=\"" + url + "\"")))
                .andExpect(content().string(containsString("Le prénom est obligatoire")));
    }

    @Test
    void updateAndDeleteInternship() throws Exception {
        String url = "/admin/internships/" + internship.getId();
        mockMvc.perform(post(url).with(csrf()).param("title", "Nouveau sujet")
                .param("startDate", "2027-02-01").param("endDate", "2027-06-30")
                .param("student", student.getId().toString()).param("company", company.getId().toString()))
                .andExpect(redirectedUrl("/admin/internships"));
        assertThat(internshipService.findById(internship.getId()).getTitle()).isEqualTo("Nouveau sujet");

        mockMvc.perform(post(url + "/delete").with(csrf())).andExpect(redirectedUrl("/admin/internships"));
        assertThat(internshipService.findByStudent(student.getId())).isEmpty();
    }

    @Test
    void updateTeacher() throws Exception {
        mockMvc.perform(post("/admin/teachers/" + teacher.getId()).with(csrf()).param("firstName", "Sami")
                .param("lastName", "Mansour").param("email", "enseignant@test.example"))
                .andExpect(redirectedUrl("/admin/teachers"));
        assertThat(teacherService.findById(teacher.getId()).getLastName()).isEqualTo("Mansour");
    }

    @Test
    void wrongDatesAreExplainedInFrench() throws Exception {
        // Date de fin avant la date de début
        mockMvc.perform(post("/admin/internships/" + internship.getId()).with(csrf()).param("title", "Sujet")
                .param("startDate", "2027-06-30").param("endDate", "2027-02-01")
                .param("student", student.getId().toString()).param("company", company.getId().toString()))
                .andExpect(content().string(containsString("La date de fin doit être après la date de début")));

        // Date impossible à lire
        mockMvc.perform(post("/admin/internships").with(csrf()).param("title", "Sujet")
                .param("startDate", "abc").param("endDate", "2027-02-01"))
                .andExpect(content().string(containsString("Valeur incorrecte")));
    }

    @Test
    void htmlTypedByUserIsNotExecuted() throws Exception {
        student.setProgram("<script>alert(1)</script>");
        mockMvc.perform(get("/admin/students"))
                .andExpect(content().string(containsString("&lt;script&gt;alert(1)")));
    }

    @Test
    @WithMockUser(username = "etudiant@test.example", roles = "STUDENT")
    void studentSeesObservationsAndMeetings() throws Exception {
        Observation observation = new Observation();
        observation.setContent("Bon travail");
        observation.setRecommendation("Ajouter des tests");
        observationService.create(internship.getId(), observation);
        FollowUpMeeting meeting = new FollowUpMeeting();
        meeting.setSubject("Point conception");
        meeting.setMeetingDate(LocalDateTime.of(2027, 3, 1, 10, 0));
        meetingService.create(internship.getId(), meeting);

        mockMvc.perform(get("/student/observations"))
                .andExpect(content().string(containsString("Bon travail")))
                .andExpect(content().string(containsString("Ajouter des tests")));
        mockMvc.perform(get("/student"))
                .andExpect(content().string(containsString("Point conception")))
                .andExpect(content().string(containsString("01/03/2027 10:00")));
    }

    @Test
    @WithMockUser(username = "enseignant@test.example", roles = "TEACHER")
    void completedInternshipCannotBeValidatedAgain() throws Exception {
        String url = "/teacher/internships/" + internship.getId();
        for (int i = 0; i < InternshipStep.values().length; i++) {
            mockMvc.perform(post(url + "/validate").with(csrf())).andExpect(flash().attributeExists("success"));
        }
        mockMvc.perform(get(url)).andExpect(content().string(containsString("Terminé")))
                .andExpect(content().string(not(containsString("Valider l"))));
        mockMvc.perform(post(url + "/validate").with(csrf())).andExpect(flash().attributeExists("error"));
    }

    private void checkPage(String url, String page) throws Exception {
        mockMvc.perform(get(url)).andExpect(status().isOk()).andExpect(view().name(page));
    }

    private Student saveStudent(String email) {
        Student newStudent = new Student();
        newStudent.setFirstName("Amine");
        newStudent.setLastName("Ben Ali");
        newStudent.setEmail(email);
        newStudent.setPassword("secret123");
        return studentService.create(newStudent);
    }
}
