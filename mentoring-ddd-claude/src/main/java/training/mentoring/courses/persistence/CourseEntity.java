package training.mentoring.courses.persistence;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import training.mentoring.courses.domain.Course;
import training.mentoring.courses.domain.CourseCode;
import training.mentoring.courses.domain.Enrollment;

/**
 * JPA entity of the courses table, mapped to and from the {@link Course} domain aggregate.
 * <p>
 * The surrogate key and the version used for optimistic locking are persistence concerns only,
 * the domain aggregate is identified by its course code.
 */
@Entity
@Table(name = "courses")
class CourseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "code", nullable = false, updatable = false)
    private String code;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "max_participants", nullable = false)
    private int maxParticipants;

    @Version
    @Column(name = "version", nullable = false)
    private long version;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "course_id", nullable = false)
    @OrderBy("enrollmentDate, id")
    private List<EnrollmentEntity> enrollments = new ArrayList<>();

    protected CourseEntity() {
        // for JPA
    }

    CourseEntity(String code) {
        this.code = code;
    }

    /**
     * Copies the state of the domain aggregate into this entity. Enrollments are matched by the
     * employee, so already persisted enrollments keep their rows.
     */
    void updateFrom(Course course) {
        if (!code.equals(course.getCode().value())) {
            throw new IllegalArgumentException("Course code must not change: " + code);
        }
        title = course.getTitle();
        maxParticipants = course.getMaxParticipants();

        Set<Long> employeeIds = course.getEnrollments().stream()
                .map(Enrollment::getEmployeeId)
                .collect(Collectors.toSet());
        enrollments.removeIf(e -> !employeeIds.contains(e.getEmployeeId()));

        Set<Long> persistedEmployeeIds = enrollments.stream()
                .map(EnrollmentEntity::getEmployeeId)
                .collect(Collectors.toSet());
        course.getEnrollments().stream()
                .filter(e -> !persistedEmployeeIds.contains(e.getEmployeeId()))
                .map(EnrollmentEntity::fromDomain)
                .forEach(enrollments::add);
    }

    Course toDomain() {
        return Course.restore(new CourseCode(code), title, maxParticipants,
                enrollments.stream().map(EnrollmentEntity::toDomain).toList());
    }

    String getCode() {
        return code;
    }

    List<EnrollmentEntity> getEnrollments() {
        return Collections.unmodifiableList(enrollments);
    }
}
