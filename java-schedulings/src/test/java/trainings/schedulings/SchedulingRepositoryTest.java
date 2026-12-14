package trainings.schedulings;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class SchedulingRepositoryTest {

    @Autowired
    SchedulingRepository repository;

    @BeforeEach
    void init() {
        repository.deleteAll();
        repository.save(new Scheduling("JAVA", LocalDate.of(2027, 3, 1)));
        repository.save(new Scheduling("JAVA", LocalDate.of(2026, 12, 1)));
        repository.save(new Scheduling("JAVA", LocalDate.of(2027, 1, 10)));
        repository.save(new Scheduling("SPRING", LocalDate.of(2027, 1, 5)));
    }

    @Test
    void findAllOrdered() {
        assertThat(repository.findAllByOrderByStartDateAsc())
                .extracting(Scheduling::getStartDate)
                .isSorted()
                .hasSize(4);
    }

    @Test
    void findNearestUpcomingByCode() {
        assertThat(repository.findFirstByCodeAndStartDateGreaterThanEqualOrderByStartDateAsc("JAVA", LocalDate.of(2027, 1, 1)))
                .get()
                .extracting(Scheduling::getStartDate)
                .isEqualTo(LocalDate.of(2027, 1, 10));
    }

    @Test
    void includesToday() {
        assertThat(repository.findFirstByCodeAndStartDateGreaterThanEqualOrderByStartDateAsc("JAVA", LocalDate.of(2027, 1, 10)))
                .get()
                .extracting(Scheduling::getStartDate)
                .isEqualTo(LocalDate.of(2027, 1, 10));
    }

    @Test
    void noUpcoming() {
        assertThat(repository.findFirstByCodeAndStartDateGreaterThanEqualOrderByStartDateAsc("JAVA", LocalDate.of(2027, 4, 1)))
                .isEmpty();
    }
}
