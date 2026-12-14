package training.mentoring.courses.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.jdbc.Sql;

import training.mentoring.courses.domain.Course;
import training.mentoring.courses.domain.CourseCode;
import training.mentoring.courses.domain.Enrollment;

/**
 * Integration test of the persistence adapter against a real PostgreSQL database with the Flyway schema.
 * Starting the context already verifies that the JPA mapping matches the schema ({@code ddl-auto=validate}).
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(JpaCourseRepositoryAdapter.class)
@Sql("/clean-database.sql")
class JpaCourseRepositoryAdapterIntegrationTest {

    private static final CourseCode CODE = new CourseCode("JAVA-01");

    private static final LocalDate TODAY = LocalDate.of(2026, 11, 28);

    @Autowired
    JpaCourseRepositoryAdapter adapter;

    @Autowired
    CourseJpaRepository jpaRepository;

    @Autowired
    TestEntityManager entityManager;

    @Test
    void saveAndLoadWithEnrollments() {
        Course course = Course.announce(CODE, "Java basics", 10);
        course.enroll(2L, TODAY);
        course.enroll(1L, TODAY.plusDays(1));
        adapter.save(course);
        entityManager.flush();
        entityManager.clear();

        Course loaded = adapter.findByCode(CODE).orElseThrow();

        assertThat(loaded.getTitle()).isEqualTo("Java basics");
        assertThat(loaded.getMaxParticipants()).isEqualTo(10);
        assertThat(loaded.getEnrollments())
                .extracting(Enrollment::getEmployeeId, Enrollment::getEnrollmentDate)
                .containsExactly(tuple(2L, TODAY), tuple(1L, TODAY.plusDays(1)));
    }

    @Test
    void saveNewEnrollmentOfLoadedCourse() {
        Course course = Course.announce(CODE, "Java basics", 10);
        course.enroll(1L, TODAY);
        adapter.save(course);
        entityManager.flush();
        entityManager.clear();

        Course loaded = adapter.findByCode(CODE).orElseThrow();
        loaded.enroll(2L, TODAY);
        adapter.save(loaded);
        entityManager.flush();
        entityManager.clear();

        assertThat(adapter.findByCode(CODE).orElseThrow().getEnrollments())
                .extracting(Enrollment::getEmployeeId)
                .containsExactly(1L, 2L);
    }

    @Test
    void findAllOrderedByCode() {
        adapter.save(Course.announce(new CourseCode("SPRING-01"), "Spring basics", 10));
        adapter.save(Course.announce(CODE, "Java basics", 10));
        entityManager.flush();
        entityManager.clear();

        assertThat(adapter.findAllOrderedByCode())
                .extracting(c -> c.getCode().value())
                .containsExactly("JAVA-01", "SPRING-01");
    }

    @Test
    void existsByCode() {
        adapter.save(Course.announce(CODE, "Java basics", 10));

        assertThat(adapter.existsByCode(CODE)).isTrue();
        assertThat(adapter.existsByCode(new CourseCode("NOPE"))).isFalse();
    }

    @Test
    void courseCodeIsUniqueInDatabase() {
        adapter.save(Course.announce(CODE, "Java basics", 10));
        entityManager.flush();

        CourseEntity duplicate = new CourseEntity(CODE.value());
        duplicate.updateFrom(Course.announce(CODE, "Java again", 5));

        assertThatThrownBy(() -> jpaRepository.saveAndFlush(duplicate))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
