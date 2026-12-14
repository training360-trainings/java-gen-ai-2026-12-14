package training.mentoring.courses.domain;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

/**
 * Aggregate root: an announced internal course with its enrollments.
 * <p>
 * The course is identified by its unique {@link CourseCode}. Guards the invariants that the number
 * of enrollments never exceeds the maximum number of participants, and that an employee is
 * enrolled at most once. The class is independent of any persistence technology.
 */
@AggregateRoot
public class Course {

    @Identity
    private final CourseCode code;

    private final String title;

    private final int maxParticipants;

    private final List<Enrollment> enrollments;

    private Course(CourseCode code, String title, int maxParticipants, Collection<Enrollment> enrollments) {
        Objects.requireNonNull(code, "Course code must not be null");
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title of the course must not be blank");
        }
        if (maxParticipants < 1) {
            throw new IllegalArgumentException("Maximum number of participants must be positive");
        }
        this.code = code;
        this.title = title.strip();
        this.maxParticipants = maxParticipants;
        this.enrollments = new ArrayList<>(enrollments);
    }

    public static Course announce(CourseCode code, String title, int maxParticipants) {
        return new Course(code, title, maxParticipants, List.of());
    }

    /**
     * Reconstitutes an already existing course, e.g. when it is loaded from a repository.
     */
    public static Course restore(CourseCode code, String title, int maxParticipants,
                                 Collection<Enrollment> enrollments) {
        Objects.requireNonNull(enrollments, "Enrollments must not be null");
        return new Course(code, title, maxParticipants, enrollments);
    }

    public Enrollment enroll(long employeeId, LocalDate enrollmentDate) {
        if (isEnrolled(employeeId)) {
            throw new AlreadyEnrolledException(code, employeeId);
        }
        if (isFull()) {
            throw new CourseFullException(code);
        }
        Enrollment enrollment = new Enrollment(employeeId, enrollmentDate);
        enrollments.add(enrollment);
        return enrollment;
    }

    public boolean isEnrolled(long employeeId) {
        return enrollments.stream().anyMatch(e -> e.getEmployeeId() == employeeId);
    }

    public boolean isFull() {
        return enrollments.size() >= maxParticipants;
    }

    public int getFreePlaces() {
        return maxParticipants - enrollments.size();
    }

    public CourseCode getCode() {
        return code;
    }

    public String getTitle() {
        return title;
    }

    public int getMaxParticipants() {
        return maxParticipants;
    }

    public List<Enrollment> getEnrollments() {
        return Collections.unmodifiableList(enrollments);
    }
}
