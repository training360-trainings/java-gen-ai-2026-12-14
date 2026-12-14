package training.mentoring.courses.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import training.mentoring.courses.application.AnnounceCourseCommand;
import training.mentoring.courses.application.CourseCodeAlreadyTakenException;
import training.mentoring.courses.application.CourseNotFoundException;
import training.mentoring.courses.application.CourseService;
import training.mentoring.courses.application.CourseViews.CourseDetailsView;
import training.mentoring.courses.application.CourseViews.CourseSummaryView;
import training.mentoring.courses.application.CourseViews.EnrollmentView;
import training.mentoring.courses.application.EnrollCommand;
import training.mentoring.courses.application.UnknownEmployeeException;
import training.mentoring.courses.domain.AlreadyEnrolledException;
import training.mentoring.courses.domain.CourseCode;
import training.mentoring.courses.domain.CourseFullException;

/**
 * Tests the REST adapter of the courses module in isolation: request and response mapping, validation,
 * status codes and the mapping of exceptions. Business logic is covered by the service tests.
 */
@WebMvcTest(CourseController.class)
class CourseControllerTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 11, 28);

    @Autowired
    MockMvcTester mvc;

    @MockitoBean
    CourseService courseService;

    @Test
    void announce() {
        when(courseService.announce(any()))
                .thenReturn(new CourseDetailsView("JAVA-01", "Java basics", 10, 10, List.of()));

        assertThat(post("/api/courses", """
                {"code": "JAVA-01", "title": "Java basics", "maxParticipants": 10}"""))
                .hasStatus(HttpStatus.CREATED)
                .hasHeader("Location", "http://localhost/api/courses/JAVA-01")
                .bodyJson().isLenientlyEqualTo("""
                        {"code": "JAVA-01", "title": "Java basics", "maxParticipants": 10, "freePlaces": 10}""");
        verify(courseService).announce(new AnnounceCourseCommand("JAVA-01", "Java basics", 10));
    }

    @Test
    void announceWithInvalidRequest() {
        assertThat(post("/api/courses", """
                {"code": "J", "title": " ", "maxParticipants": 0}"""))
                .hasStatus(HttpStatus.BAD_REQUEST);
        verifyNoInteractions(courseService);
    }

    @Test
    void announceWithTakenCode() {
        when(courseService.announce(any())).thenThrow(new CourseCodeAlreadyTakenException("JAVA-01"));

        assertThat(post("/api/courses", """
                {"code": "JAVA-01", "title": "Java basics", "maxParticipants": 10}"""))
                .hasStatus(HttpStatus.CONFLICT)
                .bodyJson().extractingPath("$.detail").isEqualTo("Course already exists with code: JAVA-01");
    }

    @Test
    void findAll() {
        when(courseService.findAll()).thenReturn(List.of(new CourseSummaryView("JAVA-01", "Java basics", 10, 9)));

        assertThat(mvc.get().uri("/api/courses"))
                .hasStatusOk()
                .bodyJson().isLenientlyEqualTo("""
                        [{"code": "JAVA-01", "title": "Java basics", "maxParticipants": 10, "freePlaces": 9}]""");
    }

    @Test
    void findByCode() {
        when(courseService.findByCode("JAVA-01")).thenReturn(new CourseDetailsView("JAVA-01", "Java basics", 10, 9,
                List.of(new EnrollmentView(1L, TODAY))));

        assertThat(mvc.get().uri("/api/courses/JAVA-01"))
                .hasStatusOk()
                .bodyJson().isLenientlyEqualTo("""
                        {"code": "JAVA-01", "freePlaces": 9,
                         "enrollments": [{"employeeId": 1, "enrollmentDate": "2026-11-28"}]}""");
    }

    @Test
    void findByUnknownCode() {
        when(courseService.findByCode("NOPE")).thenThrow(new CourseNotFoundException("NOPE"));

        assertThat(mvc.get().uri("/api/courses/NOPE"))
                .hasStatus(HttpStatus.NOT_FOUND);
    }

    @Test
    void enroll() {
        when(courseService.enroll(eq("JAVA-01"), any())).thenReturn(new EnrollmentView(1L, TODAY));

        assertThat(post("/api/courses/JAVA-01/enrollments", """
                {"employeeId": 1}"""))
                .hasStatus(HttpStatus.CREATED)
                .bodyJson().isLenientlyEqualTo("""
                        {"employeeId": 1, "enrollmentDate": "2026-11-28"}""");
        verify(courseService).enroll("JAVA-01", new EnrollCommand(1L));
    }

    @Test
    void enrollWithoutEmployee() {
        assertThat(post("/api/courses/JAVA-01/enrollments", "{}"))
                .hasStatus(HttpStatus.BAD_REQUEST);
        verifyNoInteractions(courseService);
    }

    @Test
    void enrollToFullCourse() {
        when(courseService.enroll(eq("JAVA-01"), any())).thenThrow(new CourseFullException(new CourseCode("JAVA-01")));

        assertThat(post("/api/courses/JAVA-01/enrollments", """
                {"employeeId": 1}"""))
                .hasStatus(HttpStatus.CONFLICT);
    }

    @Test
    void enrollTwice() {
        when(courseService.enroll(eq("JAVA-01"), any()))
                .thenThrow(new AlreadyEnrolledException(new CourseCode("JAVA-01"), 1L));

        assertThat(post("/api/courses/JAVA-01/enrollments", """
                {"employeeId": 1}"""))
                .hasStatus(HttpStatus.CONFLICT);
    }

    @Test
    void enrollUnknownEmployee() {
        when(courseService.enroll(eq("JAVA-01"), any())).thenThrow(new UnknownEmployeeException(99L));

        assertThat(post("/api/courses/JAVA-01/enrollments", """
                {"employeeId": 99}"""))
                .hasStatus(HttpStatus.UNPROCESSABLE_CONTENT);
    }

    @Test
    void enrollConcurrently() {
        when(courseService.enroll(eq("JAVA-01"), any())).thenThrow(new OptimisticLockingFailureException("stale"));

        assertThat(post("/api/courses/JAVA-01/enrollments", """
                {"employeeId": 1}"""))
                .hasStatus(HttpStatus.CONFLICT)
                .bodyJson().extractingPath("$.detail")
                .isEqualTo("The course was modified concurrently, please try again");
    }

    @Test
    void invalidCourseCodeInPath() {
        when(courseService.findByCode("X")).thenThrow(new IllegalArgumentException("Course code is too short"));

        assertThat(mvc.get().uri("/api/courses/X"))
                .hasStatus(HttpStatus.BAD_REQUEST);
    }

    private MockMvcTester.MockMvcRequestBuilder post(String uri, String json) {
        return mvc.post().uri(uri).contentType(MediaType.APPLICATION_JSON).content(json);
    }
}
