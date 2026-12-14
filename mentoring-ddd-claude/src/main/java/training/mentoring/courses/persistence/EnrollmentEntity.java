package training.mentoring.courses.persistence;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import training.mentoring.courses.domain.Enrollment;

/**
 * JPA entity of the enrollments table, mapped to and from the {@link Enrollment} domain entity.
 */
@Entity
@Table(name = "enrollments")
class EnrollmentEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "employee_id", nullable = false)
    private long employeeId;

    @Column(name = "enrollment_date", nullable = false)
    private LocalDate enrollmentDate;

    protected EnrollmentEntity() {
        // for JPA
    }

    EnrollmentEntity(long employeeId, LocalDate enrollmentDate) {
        this.employeeId = employeeId;
        this.enrollmentDate = enrollmentDate;
    }

    static EnrollmentEntity fromDomain(Enrollment enrollment) {
        return new EnrollmentEntity(enrollment.getEmployeeId(), enrollment.getEnrollmentDate());
    }

    Enrollment toDomain() {
        return Enrollment.restore(employeeId, enrollmentDate);
    }

    long getEmployeeId() {
        return employeeId;
    }

    LocalDate getEnrollmentDate() {
        return enrollmentDate;
    }
}
