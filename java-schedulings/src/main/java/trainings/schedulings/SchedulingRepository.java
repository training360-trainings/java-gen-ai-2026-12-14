package trainings.schedulings;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface SchedulingRepository extends JpaRepository<Scheduling, Long> {

    List<Scheduling> findAllByOrderByStartDateAsc();

    Optional<Scheduling> findFirstByCodeAndStartDateGreaterThanEqualOrderByStartDateAsc(String code, LocalDate date);
}
