package com.iit.stages.restcontroller;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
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
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.iit.stages.entity.Company;
import com.iit.stages.entity.Deliverable;
import com.iit.stages.entity.Internship;
import com.iit.stages.entity.InternshipStep;
import com.iit.stages.entity.Observation;
import com.iit.stages.entity.Student;
import com.iit.stages.entity.Teacher;
import com.iit.stages.service.CompanyService;
import com.iit.stages.service.DeliverableService;
import com.iit.stages.service.InternshipService;
import com.iit.stages.service.ObservationService;
import com.iit.stages.service.StudentService;
import com.iit.stages.service.TeacherService;

// MockMvc simule des appels HTTP, sans démarrer de vrai serveur
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@WithMockUser(roles = "ADMIN") // utilisateur connecté par défaut dans ces tests
class RestApiTests {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private CompanyService companyService;
    @Autowired
    private StudentService studentService;
    @Autowired
    private TeacherService teacherService;
    @Autowired
    private InternshipService internshipService;
    @Autowired
    private ObservationService observationService;
    @Autowired
    private DeliverableService deliverableService;

    private String companyUrl;
    private String internshipUrl;
    private Long internshipId;

    @BeforeEach
    void createData() {
        Company company = new Company();
        company.setName("Entreprise Test");
        companyService.create(company);
        companyUrl = "/api/companies/" + company.getId();

        Student student = new Student();
        student.setFirstName("Amine");
        student.setLastName("Ben Ali");
        student.setEmail("etudiant@test.example");
        student.setPassword("secret123");
        studentService.create(student);

        Teacher teacher = new Teacher();
        teacher.setFirstName("Sami");
        teacher.setLastName("Trabelsi");
        teacher.setEmail("enseignant@test.example");
        teacher.setPassword("secret123");
        teacherService.create(teacher);
        studentService.assignTeacher(student.getId(), teacher.getId());

        Internship internship = new Internship();
        internship.setTitle("Application web");
        internship.setStartDate(LocalDate.of(2027, 2, 1));
        internship.setEndDate(LocalDate.of(2027, 5, 31));
        internship.setStudent(student);
        internship.setCompany(company);
        internshipService.create(internship);
        internshipId = internship.getId();
        internshipUrl = "/api/internships/" + internshipId;
    }

    @Test
    void createAndUpdateCompany() throws Exception {
        mockMvc.perform(post("/api/companies").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\": \"Nouvelle\", \"sector\": \"Informatique\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("Nouvelle"));

        mockMvc.perform(put(companyUrl).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\": \"Nom modifié\"}"))
                .andExpect(status().isOk());
        mockMvc.perform(get(companyUrl)).andExpect(jsonPath("$.name").value("Nom modifié"));
    }

    @Test
    void invalidCompanyIsRefused() throws Exception {
        mockMvc.perform(post("/api/companies").with(csrf()).contentType(MediaType.APPLICATION_JSON).content("{\"name\": \"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Le nom de l'entreprise est obligatoire"));
    }

    @Test
    void deleteCompany() throws Exception {
        // Refusé tant que l'entreprise a un stage
        mockMvc.perform(delete(companyUrl).with(csrf())).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());

        Company withoutInternship = new Company();
        withoutInternship.setName("Sans stage");
        companyService.create(withoutInternship);
        String url = "/api/companies/" + withoutInternship.getId();
        mockMvc.perform(delete(url).with(csrf())).andExpect(status().isNoContent());
        mockMvc.perform(get(url)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Entreprise introuvable"));
    }

    @Test
    @WithMockUser(username = "enseignant@test.example", roles = "TEACHER")
    void declareProgress() throws Exception {
        mockMvc.perform(put(internshipUrl + "/progress").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"progress\": 60, \"note\": \"API terminée\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.progress").value(60))
                .andExpect(jsonPath("$.status").value("En cours"))
                .andExpect(jsonPath("$.studentName").value("Amine Ben Ali"));

        mockMvc.perform(put(internshipUrl + "/progress").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"progress\": 150}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(put(internshipUrl + "/progress").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"progress\": \"abc\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Les données envoyées sont incorrectes"));
    }

    @Test
    void statistics() throws Exception {
        mockMvc.perform(get("/api/internships/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").isNumber())
                .andExpect(jsonPath("$.planned").isNumber());
    }

    @Test
    @WithMockUser(username = "enseignant@test.example", roles = "TEACHER")
    void addObservation() throws Exception {
        mockMvc.perform(post(internshipUrl + "/observations").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"content\": \"Bon travail\", \"recommendation\": \"Ajouter des tests\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.createdAt").exists());

        mockMvc.perform(get(internshipUrl + "/observations"))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].content").value("Bon travail"));
    }

    @Test
    @WithMockUser(username = "etudiant@test.example", roles = "STUDENT")
    void addDeliverable() throws Exception {
        mockMvc.perform(post(internshipUrl + "/deliverables").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\": \"Rapport\", \"link\": \"https://example.com/rapport.pdf\"}"))
                .andExpect(status().isCreated());
        mockMvc.perform(get(internshipUrl + "/deliverables"))
                .andExpect(jsonPath("$[0].title").value("Rapport"));

        mockMvc.perform(post(internshipUrl + "/deliverables").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\": \"Piège\", \"link\": \"javascript:alert(1)\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "enseignant@test.example", roles = "TEACHER")
    void deleteObservation() throws Exception {
        Observation observation = new Observation();
        observation.setContent("À supprimer");
        observationService.create(internshipId, observation);

        mockMvc.perform(delete("/api/observations/" + observation.getId()).with(csrf()))
                .andExpect(status().isNoContent());
        mockMvc.perform(get(internshipUrl + "/observations")).andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    @WithMockUser(username = "etudiant@test.example", roles = "STUDENT")
    void deleteDeliverable() throws Exception {
        Deliverable deliverable = new Deliverable();
        deliverable.setTitle("À supprimer");
        deliverableService.create(internshipId, deliverable);

        mockMvc.perform(delete("/api/deliverables/" + deliverable.getId()).with(csrf()))
                .andExpect(status().isNoContent());
        mockMvc.perform(get(internshipUrl + "/deliverables")).andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    @WithMockUser(username = "enseignant@test.example", roles = "TEACHER")
    void completedInternshipRefusesProgress() throws Exception {
        for (int i = 0; i < InternshipStep.values().length; i++) {
            internshipService.validateCurrentStep(internshipId);
        }
        mockMvc.perform(put(internshipUrl + "/progress").contentType(MediaType.APPLICATION_JSON)
                .content("{\"progress\": 60}").with(csrf()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Ce stage est déjà terminé"));
    }

    @Test
    void unknownElementsReturn404() throws Exception {
        mockMvc.perform(get("/api/internships/999999999")).andExpect(status().isNotFound());
        mockMvc.perform(put("/api/companies/999999999").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\": \"X\"}").with(csrf())).andExpect(status().isNotFound());
        mockMvc.perform(delete("/api/companies/999999999").with(csrf())).andExpect(status().isNotFound());
    }
}
