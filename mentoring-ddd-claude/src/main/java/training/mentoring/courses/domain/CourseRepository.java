package training.mentoring.courses.domain;

import java.util.List;
import java.util.Optional;

import org.jmolecules.architecture.hexagonal.SecondaryPort;
import org.jmolecules.ddd.annotation.Repository;

/**
 * Repository of the {@link Course} aggregates. Secondary port: technology independent, implemented by the
 * persistence adapter (secondary adapter).
 */
@Repository
@SecondaryPort
public interface CourseRepository {

    /**
     * Saves a new course, or the changes of an existing one (identified by its code).
     */
    void save(Course course);

    Optional<Course> findByCode(CourseCode code);

    List<Course> findAllOrderedByCode();

    boolean existsByCode(CourseCode code);
}
