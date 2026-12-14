package training.mentoring.courses.persistence;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

import training.mentoring.courses.domain.Course;
import training.mentoring.courses.domain.CourseCode;
import training.mentoring.courses.domain.CourseRepository;

/**
 * Persistence adapter: implements the domain {@link CourseRepository} with Spring Data JPA.
 * <p>
 * When a course is loaded and saved in the same transaction, saving updates the managed JPA
 * entity loaded at the beginning, so its version guards against concurrent modifications
 * (optimistic locking).
 */
@Component
class JpaCourseRepositoryAdapter implements CourseRepository {

    private final CourseJpaRepository jpaRepository;

    JpaCourseRepositoryAdapter(CourseJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public void save(Course course) {
        String code = course.getCode().value();
        CourseEntity entity = jpaRepository.findByCode(code)
                .orElseGet(() -> new CourseEntity(code));
        entity.updateFrom(course);
        jpaRepository.save(entity);
    }

    @Override
    public Optional<Course> findByCode(CourseCode code) {
        return jpaRepository.findByCode(code.value()).map(CourseEntity::toDomain);
    }

    @Override
    public List<Course> findAllOrderedByCode() {
        return jpaRepository.findAllByOrderByCodeAsc().stream()
                .map(CourseEntity::toDomain)
                .toList();
    }

    @Override
    public boolean existsByCode(CourseCode code) {
        return jpaRepository.existsByCode(code.value());
    }
}
