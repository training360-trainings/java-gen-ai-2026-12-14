package training.mentoring.courses.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import training.mentoring.courses.domain.Course;
import training.mentoring.courses.domain.CourseCode;
import training.mentoring.courses.domain.Enrollment;

class CourseEntityTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 11, 28);

    @Test
    void mapsDomainToEntityAndBack() {
        Course course = Course.announce(new CourseCode("JAVA-01"), "Java basics", 10);
        course.enroll(1L, TODAY);

        CourseEntity entity = new CourseEntity("JAVA-01");
        entity.updateFrom(course);
        Course restored = entity.toDomain();

        assertThat(restored.getCode()).isEqualTo(course.getCode());
        assertThat(restored.getTitle()).isEqualTo("Java basics");
        assertThat(restored.getMaxParticipants()).isEqualTo(10);
        assertThat(restored.getEnrollments())
                .extracting(Enrollment::getEmployeeId, Enrollment::getEnrollmentDate)
                .containsExactly(tuple(1L, TODAY));
    }

    @Test
    void keepsPersistedEnrollmentsAndAddsNewOnes() {
        CourseEntity entity = new CourseEntity("JAVA-01");
        Course course = Course.announce(new CourseCode("JAVA-01"), "Java basics", 10);
        course.enroll(1L, TODAY);
        entity.updateFrom(course);
        EnrollmentEntity persisted = entity.getEnrollments().getFirst();

        Course loaded = entity.toDomain();
        loaded.enroll(2L, TODAY);
        entity.updateFrom(loaded);

        assertThat(entity.getEnrollments()).hasSize(2);
        assertThat(entity.getEnrollments().getFirst()).isSameAs(persisted);
        assertThat(entity.getEnrollments().get(1).getEmployeeId()).isEqualTo(2L);
    }

    @Test
    void codeMustNotChange() {
        CourseEntity entity = new CourseEntity("JAVA-01");
        Course other = Course.announce(new CourseCode("JAVA-02"), "Java basics", 10);

        assertThatThrownBy(() -> entity.updateFrom(other))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
