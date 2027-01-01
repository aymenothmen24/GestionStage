package com.iit.stages.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

import com.iit.stages.entity.Company;
import com.iit.stages.entity.Deliverable;
import com.iit.stages.entity.FollowUpMeeting;
import com.iit.stages.entity.Internship;
import com.iit.stages.entity.InternshipStep;
import com.iit.stages.entity.Observation;
import com.iit.stages.entity.Student;
import com.iit.stages.entity.Teacher;
import com.iit.stages.service.CompanyService;
import com.iit.stages.service.DeliverableService;
import com.iit.stages.service.InternshipService;
import com.iit.stages.service.MeetingService;
import com.iit.stages.service.ObservationService;
import com.iit.stages.service.StudentService;
import com.iit.stages.service.TeacherService;

/** Connexion, rôles et accès aux données des autres utilisateurs. */
@SpringBootTest(properties = { "app.admin.email=admin@test.example", "app.admin.password=admin-test" })
@AutoConfigureMockMvc
@Transactional
class SecurityTests {

    private static final String PASSWORD = "secret123";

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
    private DeliverableService deliverableService;

    // teacher1 encadre student1, qui a un stage. teacher2 et student2 n'ont aucun lien avec ce stage.
    private final RequestPostProcessor admin = user("admin@test.example").roles("ADMIN");
    private final RequestPostProcessor teacher1 = user("enseignant1@test.example").roles("TEACHER");
    private final RequestPostProcessor teacher2 = user("enseignant2@test.example").roles("TEACHER");
    private final RequestPostProcessor student1 = user("etudiant1@test.example").roles("STUDENT");
    private final RequestPostProcessor student2 = user("etudiant2@test.example").roles("STUDENT");

    private Internship internship;
    private String apiUrl;
    private String pageUrl;

    @BeforeEach
    void createData() {
        Teacher teacher = saveTeacher("enseignant1@test.example");
        saveTeacher("enseignant2@test.example");
        Student student = saveStudent("etudiant1@test.example");
        saveStudent("etudiant2@test.example");
        studentService.assignTeacher(student.getId(), teacher.getId());

        Company company = new Company();
        company.setName("Entreprise Test");
        companyService.create(company);

        internship = new Internship();
        internship.setTitle("Application web");
        internship.setStartDate(LocalDate.of(2027, 2, 1));
        internship.setEndDate(LocalDate.of(2027, 5, 31));
        internship.setStudent(student);
        internship.setCompany(company);
        internshipService.create(internship);
        apiUrl = "/api/internships/" + internship.getId();
        pageUrl = "/teacher/internships/" + internship.getId();
    }

    @Test
    void loginGivesTheRightRole() throws Exception {
        mockMvc.perform(formLogin().user("admin@test.example").password("admin-test"))
                .andExpect(authenticated().withRoles("ADMIN")).andExpect(redirectedUrl("/"));
        mockMvc.perform(formLogin().user("enseignant1@test.example").password(PASSWORD))
                .andExpect(authenticated().withRoles("TEACHER"));
        mockMvc.perform(formLogin().user("etudiant1@test.example").password(PASSWORD))
                .andExpect(authenticated().withRoles("STUDENT"));
        mockMvc.perform(formLogin().user("etudiant1@test.example").password("mauvais"))
                .andExpect(unauthenticated()).andExpect(redirectedUrl("/login?error"));
    }

    @Test
    void accountWithoutPasswordCannotLogin() throws Exception {
        // Cas des fiches créées avant l'ajout de la connexion
        internship.getStudent().setPassword(null);
        mockMvc.perform(formLogin().user("etudiant1@test.example").password(PASSWORD))
                .andExpect(unauthenticated());
    }

    @Test
    void homeRedirectsToTheRightSpace() throws Exception {
        mockMvc.perform(get("/").with(admin)).andExpect(redirectedUrl("/admin"));
        mockMvc.perform(get("/").with(teacher1)).andExpect(redirectedUrl("/teacher"));
        mockMvc.perform(get("/").with(student1)).andExpect(redirectedUrl("/student"));
    }

    @Test
    void anonymousUserMustLogin() throws Exception {
        mockMvc.perform(get("/login")).andExpect(status().isOk());
        mockMvc.perform(get("/admin").accept(MediaType.TEXT_HTML)).andExpect(redirectedUrl("/login"));
        mockMvc.perform(get("/api/companies")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/me")).andExpect(status().isUnauthorized());
    }

    // Les pages du front JavaScript sont publiques, car elles ne contiennent aucune donnée
    @Test
    void javascriptFrontIsPublic() throws Exception {
        for (String page : new String[] { "companies", "statistics", "progress", "deliverables", "observations" }) {
            mockMvc.perform(get("/csr/" + page + ".html")).andExpect(status().isOk());
        }
    }

    @Test
    void currentUserIsGivenToJavascriptFront() throws Exception {
        mockMvc.perform(get("/api/me").with(admin)).andExpect(jsonPath("$.role").value("admin"))
                .andExpect(jsonPath("$.csrfHeader").isNotEmpty()).andExpect(jsonPath("$.csrfToken").isNotEmpty());
        mockMvc.perform(get("/api/me").with(teacher1)).andExpect(jsonPath("$.role").value("teacher"))
                .andExpect(jsonPath("$.internshipId").isEmpty());
        mockMvc.perform(get("/api/me").with(student1)).andExpect(jsonPath("$.role").value("student"))
                .andExpect(jsonPath("$.internshipId").value(internship.getId()));
        mockMvc.perform(get("/api/me").with(student2)).andExpect(jsonPath("$.internshipId").isEmpty());
    }

    @Test
    void eachRoleStaysInItsSpace() throws Exception {
        checkForbidden("/admin", teacher1, student1);
        checkForbidden("/admin/students", teacher1, student1);
        checkForbidden("/teacher", admin, student1);
        checkForbidden("/student", admin, teacher1);
        checkForbidden("/api/companies", teacher1, student1);
        checkForbidden("/api/internships/statistics", teacher1, student1);
    }

    @Test
    void internshipIsVisibleOnlyByItsUsers() throws Exception {
        for (String url : new String[] { apiUrl, apiUrl + "/observations", apiUrl + "/deliverables" }) {
            mockMvc.perform(get(url).with(student1)).andExpect(status().isOk());
            mockMvc.perform(get(url).with(teacher1)).andExpect(status().isOk());
            checkForbidden(url, student2, teacher2);
        }
        mockMvc.perform(get(pageUrl).with(teacher1)).andExpect(status().isOk());
        checkForbidden(pageUrl, teacher2);
        checkForbidden(pageUrl + "/meetings", teacher2);
    }

    @Test
    void otherTeacherCannotChangeInternship() throws Exception {
        FollowUpMeeting meeting = new FollowUpMeeting();
        meeting.setSubject("Suivi");
        meeting.setMeetingDate(LocalDateTime.of(2027, 3, 1, 10, 0));
        meetingService.create(internship.getId(), meeting);
        String meetingUrl = "/teacher/meetings/" + meeting.getId();
        Observation observation = new Observation();
        observation.setContent("Bon travail");
        observationService.create(internship.getId(), observation);

        mockMvc.perform(post(pageUrl + "/validate").with(teacher2).with(csrf())).andExpect(status().isForbidden());
        mockMvc.perform(post(pageUrl + "/meetings").with(teacher2).with(csrf())
                .param("subject", "X").param("meetingDate", "2027-03-01T10:00")).andExpect(status().isForbidden());
        checkForbidden(meetingUrl + "/edit", teacher2);
        mockMvc.perform(post(meetingUrl).with(teacher2).with(csrf())
                .param("subject", "X").param("meetingDate", "2027-03-01T10:00")).andExpect(status().isForbidden());
        mockMvc.perform(post(meetingUrl + "/delete").with(teacher2).with(csrf())).andExpect(status().isForbidden());
        mockMvc.perform(post(apiUrl + "/observations").with(teacher2).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content("{\"content\": \"X\"}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/observations/" + observation.getId()).with(teacher2).with(csrf()))
                .andExpect(status().isForbidden());

        assertThat(internship.getCurrentStep()).isEqualTo(InternshipStep.ANALYSIS);
        assertThat(meetingService.findByInternship(internship.getId())).containsExactly(meeting);
        assertThat(meeting.getSubject()).isEqualTo("Suivi");
        assertThat(observationService.findByInternship(internship.getId())).containsExactly(observation);
    }

    @Test
    void otherStudentCannotChangeInternship() throws Exception {
        Deliverable deliverable = new Deliverable();
        deliverable.setTitle("Rapport");
        deliverableService.create(internship.getId(), deliverable);

        mockMvc.perform(put(apiUrl + "/progress").with(student2).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content("{\"progress\": 90}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(post(apiUrl + "/deliverables").with(student2).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content("{\"title\": \"X\"}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/deliverables/" + deliverable.getId()).with(student2).with(csrf()))
                .andExpect(status().isForbidden());

        assertThat(internship.getProgress()).isZero();
        assertThat(deliverableService.findByInternship(internship.getId())).containsExactly(deliverable);
    }

    @Test
    void studentCannotWriteObservationsNorTeacherDeclareProgress() throws Exception {
        mockMvc.perform(post(apiUrl + "/observations").with(student1).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content("{\"content\": \"X\"}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(put(apiUrl + "/progress").with(teacher1).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content("{\"progress\": 90}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void changesWithoutCsrfTokenAreRefused() throws Exception {
        mockMvc.perform(put(apiUrl + "/progress").with(student1)
                .contentType(MediaType.APPLICATION_JSON).content("{\"progress\": 90}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void userWhoseEmailWasChangedMustLoginAgain() throws Exception {
        internship.getStudent().setEmail("nouveau@test.example");
        mockMvc.perform(get("/student").with(student1)).andExpect(status().isForbidden());
    }

    @Test
    void passwordHashIsNeverSentToTheBrowser() throws Exception {
        mockMvc.perform(get("/admin/students/" + internship.getStudent().getId() + "/edit").with(admin))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("$2a$"))));
    }

    private void checkForbidden(String url, RequestPostProcessor... users) throws Exception {
        for (RequestPostProcessor connectedUser : users) {
            mockMvc.perform(get(url).with(connectedUser)).andExpect(status().isForbidden());
        }
    }

    private Teacher saveTeacher(String email) {
        Teacher teacher = new Teacher();
        teacher.setFirstName("Sami");
        teacher.setLastName("Trabelsi");
        teacher.setEmail(email);
        teacher.setPassword(PASSWORD);
        return teacherService.create(teacher);
    }

    private Student saveStudent(String email) {
        Student student = new Student();
        student.setFirstName("Amine");
        student.setLastName("Ben Ali");
        student.setEmail(email);
        student.setPassword(PASSWORD);
        return studentService.create(student);
    }
}
