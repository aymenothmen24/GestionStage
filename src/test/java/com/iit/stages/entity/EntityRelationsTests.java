package com.iit.stages.entity;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

// Chaque test est annulé à la fin (rollback) : aucune donnée ne reste dans la base.
// Replace.NONE : on utilise la vraie base MySQL, pas une base en mémoire.
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class EntityRelationsTests {

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void internshipIsLinkedToStudentTeacherAndCompany() {
        Internship saved = saveInternship();

        Internship found = entityManager.find(Internship.class, saved.getId());

        assertThat(found.getStudent().getLastName()).isEqualTo("Ben Ali");
        assertThat(found.getStudent().getTeacher().getLastName()).isEqualTo("Trabelsi");
        assertThat(found.getCompany().getName()).isEqualTo("Entreprise Test");
        assertThat(found.getDeliverables()).hasSize(1);
        assertThat(found.getStatus()).isEqualTo(InternshipStatus.PLANNED);
    }

    @Test
    void deletingStudentDeletesInternshipButKeepsTeacherAndCompany() {
        Internship saved = saveInternship();
        Student student = entityManager.find(Student.class, saved.getStudent().getId());
        Long teacherId = student.getTeacher().getId();
        Long deliverableId = student.getInternship().getDeliverables().get(0).getId();

        entityManager.remove(student);
        entityManager.flush();
        entityManager.clear();

        assertThat(entityManager.find(Internship.class, saved.getId())).isNull();
        assertThat(entityManager.find(Deliverable.class, deliverableId)).isNull();
        assertThat(entityManager.find(Teacher.class, teacherId)).isNotNull();
        assertThat(entityManager.find(Company.class, saved.getCompany().getId())).isNotNull();
    }

    private Internship saveInternship() {
        Teacher teacher = new Teacher();
        teacher.setFirstName("Sami");
        teacher.setLastName("Trabelsi");
        teacher.setEmail("enseignant@test.example");
        entityManager.persist(teacher);

        Student student = new Student();
        student.setFirstName("Amine");
        student.setLastName("Ben Ali");
        student.setEmail("etudiant@test.example");
        student.setTeacher(teacher);
        entityManager.persist(student);

        Company company = new Company();
        company.setName("Entreprise Test");
        entityManager.persist(company);

        Internship internship = new Internship();
        internship.setTitle("Application web");
        internship.setStartDate(LocalDate.of(2027, 2, 1));
        internship.setEndDate(LocalDate.of(2027, 5, 31));
        internship.setStudent(student);
        internship.setCompany(company);
        entityManager.persist(internship);

        Deliverable deliverable = new Deliverable();
        deliverable.setTitle("Rapport");
        deliverable.setLink("https://example.com/rapport.pdf");
        deliverable.setInternship(internship);
        entityManager.persist(deliverable);

        // Envoie les données à MySQL puis vide la mémoire, pour relire vraiment la base
        entityManager.flush();
        entityManager.clear();
        return internship;
    }
}
