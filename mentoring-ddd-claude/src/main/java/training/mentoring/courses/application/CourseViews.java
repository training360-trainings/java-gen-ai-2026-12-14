package training.mentoring.courses.application;

import java.time.LocalDate;
import java.util.List;

import training.mentoring.courses.domain.Course;
import training.mentoring.courses.domain.Enrollment;

/**
 * Read models returned by the application layer of the courses module.
 */
public final class CourseViews {

    private CourseViews() {
    }

    public record CourseSummaryView(String code, String title, int maxParticipants, int freePlaces) {

        static CourseSummaryView of(Course course) {
            return new CourseSummaryView(course.getCode().value(), course.getTitle(),
                    course.getMaxParticipants(), course.getFreePlaces());
        }
    }

    public record CourseDetailsView(String code, String title, int maxParticipants, int freePlaces,
                                    List<EnrollmentView> enrollments) {

        static CourseDetailsView of(Course course) {
            return new CourseDetailsView(course.getCode().value(), course.getTitle(),
                    course.getMaxParticipants(), course.getFreePlaces(),
                    course.getEnrollments().stream().map(EnrollmentView::of).toList());
        }
    }

    public record EnrollmentView(long employeeId, LocalDate enrollmentDate) {

        static EnrollmentView of(Enrollment enrollment) {
            return new EnrollmentView(enrollment.getEmployeeId(), enrollment.getEnrollmentDate());
        }
    }
}
