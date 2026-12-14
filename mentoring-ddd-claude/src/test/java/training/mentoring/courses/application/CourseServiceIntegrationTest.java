package training.mentoring.courses.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.modulith.test.ApplicationModuleTest;
import org.springframework.test.context.bean.override.convention.TestBean;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.Transactional;

import training.mentoring.courses.application.CourseViews.CourseDetailsView;
import training.mentoring.courses.application.CourseViews.CourseSummaryView;
import training.mentoring.courses.application.CourseViews.EnrollmentView;
import training.mentoring.courses.domain.AlreadyEnrolledException;
import training.mentoring.courses.domain.CourseFullException;
import training.mentoring.employees.EmployeeLookup;

/**
 * Integration test of the courses module driven through its primary port, the {@link CourseService}.
 * <p>
 * The module is bootstrapped alone, the employees module is replaced by a mock of its public API.
 */
@ApplicationModuleTest
@Sql("/clean-database.sql")
@Transactional
class CourseServiceIntegrationTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 11, 28);

    @Autowired
    CourseService courseService;

    @MockitoBean
    EmployeeLookup employeeLookup;

    @TestBean
    Clock clock;

    static Clock clock() {
        ZoneId zone = ZoneId.systemDefault();
        return Clock.fixed(TODAY.atStartOfDay(zone).toInstant(), zone);
    }

    @BeforeEach
    void everyoneIsEmployed() {
        when(employeeLookup.isEmployed(anyLong())).thenReturn(true);
    }

    @Test
    void announceCourse() {
        courseService.announce(new AnnounceCourseCommand("JAVA-01", "Java basics", 10));

        CourseDetailsView course = courseService.findByCode("JAVA-01");
        assertThat(course.title()).isEqualTo("Java basics");
        assertThat(course.freePlaces()).isEqualTo(10);
        assertThat(course.enrollments()).isEmpty();
    }

    @Test
    void courseCodeMustBeUnique() {
        courseService.announce(new AnnounceCourseCommand("JAVA-01", "Java basics", 10));

        assertThatThrownBy(() -> courseService.announce(new AnnounceCourseCommand("JAVA-01", "Java again", 5)))
                .isInstanceOf(CourseCodeAlreadyTakenException.class);
    }

    @Test
    void listCoursesOrderedByCode() {
        courseService.announce(new AnnounceCourseCommand("SPRING-01", "Spring basics", 10));
        courseService.announce(new AnnounceCourseCommand("JAVA-01", "Java basics", 10));

        assertThat(courseService.findAll())
                .extracting(CourseSummaryView::code)
                .containsExactly("JAVA-01", "SPRING-01");
    }

    @Test
    void unknownCourse() {
        assertThatThrownBy(() -> courseService.findByCode("NOPE"))
                .isInstanceOf(CourseNotFoundException.class);
    }

    @Test
    void enroll() {
        courseService.announce(new AnnounceCourseCommand("JAVA-01", "Java basics", 10));

        EnrollmentView enrollment = courseService.enroll("JAVA-01", new EnrollCommand(1L));

        assertThat(enrollment).isEqualTo(new EnrollmentView(1L, TODAY));
        CourseDetailsView course = courseService.findByCode("JAVA-01");
        assertThat(course.freePlaces()).isEqualTo(9);
        assertThat(course.enrollments()).containsExactly(new EnrollmentView(1L, TODAY));
    }

    @Test
    void cannotEnrollToFullCourse() {
        courseService.announce(new AnnounceCourseCommand("JAVA-01", "Java basics", 1));
        courseService.enroll("JAVA-01", new EnrollCommand(1L));

        assertThatThrownBy(() -> courseService.enroll("JAVA-01", new EnrollCommand(2L)))
                .isInstanceOf(CourseFullException.class);
    }

    @Test
    void cannotEnrollTwice() {
        courseService.announce(new AnnounceCourseCommand("JAVA-01", "Java basics", 10));
        courseService.enroll("JAVA-01", new EnrollCommand(1L));

        assertThatThrownBy(() -> courseService.enroll("JAVA-01", new EnrollCommand(1L)))
                .isInstanceOf(AlreadyEnrolledException.class);
    }

    @Test
    void onlyEmployeesCanEnroll() {
        courseService.announce(new AnnounceCourseCommand("JAVA-01", "Java basics", 10));
        when(employeeLookup.isEmployed(99L)).thenReturn(false);

        assertThatThrownBy(() -> courseService.enroll("JAVA-01", new EnrollCommand(99L)))
                .isInstanceOf(UnknownEmployeeException.class);
    }

    @Test
    void cannotEnrollToUnknownCourse() {
        assertThatThrownBy(() -> courseService.enroll("NOPE", new EnrollCommand(1L)))
                .isInstanceOf(CourseNotFoundException.class);
    }
}
