package training.mentoring.courses.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

class CourseTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 11, 28);

    @Test
    void announce() {
        Course course = Course.announce(new CourseCode("JAVA-01"), " Java basics ", 10);

        assertThat(course.getCode()).isEqualTo(new CourseCode("JAVA-01"));
        assertThat(course.getTitle()).isEqualTo("Java basics");
        assertThat(course.getFreePlaces()).isEqualTo(10);
        assertThat(course.getEnrollments()).isEmpty();
    }

    @Test
    void announceWithInvalidMaxParticipants() {
        assertThatThrownBy(() -> Course.announce(new CourseCode("JAVA-01"), "Java basics", 0))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void announceWithBlankTitle() {
        assertThatThrownBy(() -> Course.announce(new CourseCode("JAVA-01"), " ", 5))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void enroll() {
        Course course = Course.announce(new CourseCode("JAVA-01"), "Java basics", 2);

        Enrollment enrollment = course.enroll(1L, TODAY);

        assertThat(enrollment.getEmployeeId()).isEqualTo(1L);
        assertThat(enrollment.getEnrollmentDate()).isEqualTo(TODAY);
        assertThat(course.getFreePlaces()).isEqualTo(1);
        assertThat(course.isEnrolled(1L)).isTrue();
    }

    @Test
    void enrollWhenFull() {
        Course course = Course.announce(new CourseCode("JAVA-01"), "Java basics", 1);
        course.enroll(1L, TODAY);

        assertThat(course.isFull()).isTrue();
        assertThatThrownBy(() -> course.enroll(2L, TODAY))
                .isInstanceOf(CourseFullException.class);
    }

    @Test
    void restore() {
        Course course = Course.restore(new CourseCode("JAVA-01"), "Java basics", 2,
                List.of(Enrollment.restore(1L, TODAY)));

        assertThat(course.isEnrolled(1L)).isTrue();
        assertThat(course.getFreePlaces()).isEqualTo(1);
    }

    @Test
    void restoredCourseGuardsInvariants() {
        Course course = Course.restore(new CourseCode("JAVA-01"), "Java basics", 1,
                List.of(Enrollment.restore(1L, TODAY)));

        assertThatThrownBy(() -> course.enroll(1L, TODAY))
                .isInstanceOf(AlreadyEnrolledException.class);
        assertThatThrownBy(() -> course.enroll(2L, TODAY))
                .isInstanceOf(CourseFullException.class);
    }

    @Test
    void enrollTwice() {
        Course course = Course.announce(new CourseCode("JAVA-01"), "Java basics", 5);
        course.enroll(1L, TODAY);

        assertThatThrownBy(() -> course.enroll(1L, TODAY))
                .isInstanceOf(AlreadyEnrolledException.class);
    }
}
