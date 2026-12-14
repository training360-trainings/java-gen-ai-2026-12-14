package training.mentoring.courses.domain;

import java.time.LocalDate;
import java.util.Objects;

import org.jmolecules.ddd.annotation.Identity;

/**
 * Entity inside the {@link Course} aggregate: an employee enrolled to the course.
 * <p>
 * An employee can be enrolled to a course only once, so within the aggregate the enrollment is
 * identified by the employee. The employee is referenced only by its identifier, since it
 * belongs to another module.
 */
@org.jmolecules.ddd.annotation.Entity
public class Enrollment {

    @Identity
    private final long employeeId;

    private final LocalDate enrollmentDate;

    Enrollment(long employeeId, LocalDate enrollmentDate) {
        this.employeeId = employeeId;
        this.enrollmentDate = Objects.requireNonNull(enrollmentDate, "Enrollment date must not be null");
    }

    /**
     * Reconstitutes an already existing enrollment, e.g. when its course is loaded from a repository.
     */
    public static Enrollment restore(long employeeId, LocalDate enrollmentDate) {
        return new Enrollment(employeeId, enrollmentDate);
    }

    public long getEmployeeId() {
        return employeeId;
    }

    public LocalDate getEnrollmentDate() {
        return enrollmentDate;
    }
}
