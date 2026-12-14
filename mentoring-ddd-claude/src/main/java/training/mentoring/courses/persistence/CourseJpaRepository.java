package training.mentoring.courses.persistence;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

interface CourseJpaRepository extends JpaRepository<CourseEntity, Long> {

    @EntityGraph(attributePaths = "enrollments")
    List<CourseEntity> findAllByOrderByCodeAsc();

    @EntityGraph(attributePaths = "enrollments")
    Optional<CourseEntity> findByCode(String code);

    boolean existsByCode(String code);
}
