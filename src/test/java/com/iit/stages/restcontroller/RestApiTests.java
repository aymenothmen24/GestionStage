package com.iit.stages.restcontroller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

import com.iit.stages.entity.Company;
import com.iit.stages.entity.Deliverable;
import com.iit.stages.entity.Internship;
import com.iit.stages.entity.InternshipStatus;
import com.iit.stages.entity.Observation;
import com.iit.stages.entity.Student;
import com.iit.stages.entity.Teacher;
import com.iit.stages.service.CompanyService;
import com.iit.stages.service.DeliverableService;
import com.iit.stages.service.InternshipService;
import com.iit.stages.service.ObservationService;
import com.iit.stages.service.StudentService;
import com.iit.stages.service.TeacherService;

// MockMvc simule les appels HTTP sans démarrer de serveur. Les données sont annulées après chaque test.
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class RestApiTests {

    // Utilisateurs simulés, avec leur rôle
    private static final RequestPostProcessor ADMIN = user("admin@test.example").roles("ADMIN");
    private static final RequestPostProcessor TEACHER = user("enseignant@test.example").roles("TEACHER");
    private static final RequestPostProcessor OTHER_TEACHER = user("enseignant2@test.example").roles("TEACHER");
    private static final RequestPostProcessor STUDENT = user("etudiant@test.example").roles("STUDENT");
    private static final RequestPostProcessor OTHER_STUDENT = user("etudiant2@test.example").roles("STUDENT");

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
    private ObservationService observationService;
    @Autowired
    private DeliverableService deliverableService;

    private Company company;
    private Internship internship;
    private String internshipUrl;

    @BeforeEach
    void createData() {
        Teacher teacher = createTeacher("enseignant@test.example");
        createTeacher("enseignant2@test.example");
        Student student = createStudent("etudiant@test.example");
        createStudent("etudiant2@test.example");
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
        internshipUrl = "/api/internships/" + internship.getId();
    }

    @Test
    void adminListsAndReadsCompanies() throws Exception {
        mockMvc.perform(get("/api/companies").with(ADMIN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].name", hasItem("Entreprise Test")));

        mockMvc.perform(get("/api/companies/" + company.getId()).with(ADMIN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Entreprise Test"))
                .andExpect(jsonPath("$.internships").doesNotExist());
    }

    @Test
    void adminCreatesUpdatesAndDeletesCompany() throws Exception {
        mockMvc.perform(json(post("/api/companies"), "{\"name\":\"Nouvelle\",\"email\":\"\"}").with(ADMIN))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Nouvelle"));

        Company other = new Company();
        other.setName("Sans stage");
        String url = "/api/companies/" + companyService.create(other).getId();

        mockMvc.perform(json(put(url), "{\"name\":\"Modifiée\",\"sector\":\"Informatique\"}").with(ADMIN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Modifiée"))
                .andExpect(jsonPath("$.sector").value("Informatique"));

        mockMvc.perform(delete(url).with(csrf()).with(ADMIN)).andExpect(status().isNoContent());
        mockMvc.perform(get(url).with(ADMIN)).andExpect(status().isNotFound());
    }

    @Test
    void invalidCompanyReturnsFieldErrors() throws Exception {
        mockMvc.perform(json(post("/api/companies"), "{\"name\":\" \",\"email\":\"invalide\"}").with(ADMIN))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.name").value("Le nom de l'entreprise est obligatoire"))
                .andExpect(jsonPath("$.fieldErrors.email").value("L'email n'est pas valide"));
    }

    @Test
    void companyWithInternshipCannotBeDeleted() throws Exception {
        mockMvc.perform(delete("/api/companies/" + company.getId()).with(csrf()).with(ADMIN))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void unknownIdAndUnreadableDataReturnClearErrors() throws Exception {
        mockMvc.perform(get("/api/companies/0").with(ADMIN))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Entreprise introuvable"));
        mockMvc.perform(get("/api/companies/abc").with(ADMIN)).andExpect(status().isBadRequest());
        mockMvc.perform(json(post("/api/companies"), "{pas du json").with(ADMIN))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Les données envoyées sont incorrectes"));
    }

    @Test
    void internshipIsReadableByItsUsersWithoutPrivateData() throws Exception {
        for (RequestPostProcessor allowed : new RequestPostProcessor[] { ADMIN, TEACHER, STUDENT }) {
            mockMvc.perform(get(internshipUrl).with(allowed))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.startDate").value("2027-02-01"))
                    .andExpect(jsonPath("$.statusLabel").value("Planifié"))
                    .andExpect(jsonPath("$.studentName").value("Amine Ben Ali"))
                    .andExpect(jsonPath("$.teacherName").value("Sami Trabelsi"))
                    .andExpect(jsonPath("$..password").isEmpty());
        }
    }

    @Test
    void apiRefusesVisitorsWrongRolesAndOtherUsers() throws Exception {
        // Sans connexion : 401. Mauvais rôle, ou stage d'un autre utilisateur : 403.
        mockMvc.perform(get(internshipUrl)).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/companies").with(STUDENT)).andExpect(status().isForbidden());

        String[] urls = { internshipUrl, internshipUrl + "/observations", internshipUrl + "/deliverables" };
        for (String url : urls) {
            mockMvc.perform(get(url).with(OTHER_TEACHER)).andExpect(status().isForbidden());
            mockMvc.perform(get(url).with(OTHER_STUDENT)).andExpect(status().isForbidden());
        }
        mockMvc.perform(json(put(internshipUrl + "/progress"), "{\"progress\":50}").with(OTHER_STUDENT))
                .andExpect(status().isForbidden());
        assertThat(internship.getProgress()).isZero();
    }

    @Test
    void studentDeclaresProgress() throws Exception {
        String url = internshipUrl + "/progress";
        mockMvc.perform(json(put(url), "{\"progress\":60,\"note\":\"Maquettes terminées\"}").with(STUDENT))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.progress").value(60))
                .andExpect(jsonPath("$.progressNote").value("Maquettes terminées"))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));

        mockMvc.perform(json(put(url), "{\"progress\":101}").with(STUDENT))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.progress").value("Le maximum est 100"));
        mockMvc.perform(json(put(url), "{}").with(STUDENT)).andExpect(status().isBadRequest());

        internship.setStatus(InternshipStatus.COMPLETED);
        mockMvc.perform(json(put(url), "{\"progress\":70}").with(STUDENT)).andExpect(status().isConflict());
    }

    @Test
    void statisticsMatchInternships() throws Exception {
        // La base peut déjà contenir des stages : on compare avec le service
        mockMvc.perform(get("/api/internships/statistics").with(ADMIN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(internshipService.countAll()))
                .andExpect(jsonPath("$.planned").value(internshipService.countByStatus(InternshipStatus.PLANNED)))
                .andExpect(jsonPath("$.inProgress")
                        .value(internshipService.countByStatus(InternshipStatus.IN_PROGRESS)))
                .andExpect(jsonPath("$.completed")
                        .value(internshipService.countByStatus(InternshipStatus.COMPLETED)));
    }

    @Test
    void onlySupervisorManagesObservations() throws Exception {
        String url = internshipUrl + "/observations";
        String body = "{\"content\":\"Bon travail\",\"recommendation\":\"Ajouter des tests\"}";
        mockMvc.perform(json(post(url), body).with(TEACHER))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.createdAt").value(LocalDate.now().toString()));
        mockMvc.perform(json(post(url), body).with(OTHER_TEACHER)).andExpect(status().isForbidden());
        mockMvc.perform(json(post(url), "{\"content\":\"\"}").with(TEACHER)).andExpect(status().isBadRequest());

        // L'étudiant peut lire, mais pas supprimer
        mockMvc.perform(get(url).with(STUDENT))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].content").value("Bon travail"));

        Observation observation = observationService.findByInternship(internship.getId()).get(0);
        String observationUrl = "/api/observations/" + observation.getId();
        mockMvc.perform(delete(observationUrl).with(csrf()).with(STUDENT)).andExpect(status().isForbidden());
        mockMvc.perform(delete(observationUrl).with(csrf()).with(OTHER_TEACHER)).andExpect(status().isForbidden());
        mockMvc.perform(delete(observationUrl).with(csrf()).with(TEACHER)).andExpect(status().isNoContent());
        assertThat(observationService.findByInternship(internship.getId())).isEmpty();
    }

    @Test
    void onlyOwnerManagesDeliverables() throws Exception {
        String url = internshipUrl + "/deliverables";
        String body = "{\"title\":\"Rapport\",\"link\":\"https://example.com/rapport\"}";
        mockMvc.perform(json(post(url), body).with(STUDENT))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Rapport"));
        mockMvc.perform(json(post(url), body).with(OTHER_STUDENT)).andExpect(status().isForbidden());
        mockMvc.perform(json(post(url), "{\"title\":\"Piège\",\"link\":\"javascript:alert(1)\"}").with(STUDENT))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.link").isNotEmpty());

        // L'enseignant peut lire, mais pas supprimer
        mockMvc.perform(get(url).with(TEACHER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        Deliverable deliverable = deliverableService.findByInternship(internship.getId()).get(0);
        String deliverableUrl = "/api/deliverables/" + deliverable.getId();
        mockMvc.perform(delete(deliverableUrl).with(csrf()).with(TEACHER)).andExpect(status().isForbidden());
        mockMvc.perform(delete(deliverableUrl).with(csrf()).with(OTHER_STUDENT)).andExpect(status().isForbidden());
        mockMvc.perform(delete(deliverableUrl).with(csrf()).with(STUDENT)).andExpect(status().isNoContent());
        assertThat(deliverableService.findByInternship(internship.getId())).isEmpty();
    }

    // Ajoute le JSON et le jeton CSRF, comme le fait api.js
    private MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder request, String body) {
        return request.contentType(MediaType.APPLICATION_JSON).content(body).with(csrf());
    }

    private Teacher createTeacher(String email) {
        Teacher teacher = new Teacher();
        teacher.setFirstName("Sami");
        teacher.setLastName("Trabelsi");
        teacher.setEmail(email);
        teacher.setPassword("secret123");
        return teacherService.create(teacher);
    }

    private Student createStudent(String email) {
        Student student = new Student();
        student.setFirstName("Amine");
        student.setLastName("Ben Ali");
        student.setEmail(email);
        student.setPassword("secret123");
        return studentService.create(student);
    }
}
