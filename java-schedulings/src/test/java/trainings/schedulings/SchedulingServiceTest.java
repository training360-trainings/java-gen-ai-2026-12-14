package trainings.schedulings;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SchedulingServiceTest {

    static final LocalDate TODAY = LocalDate.of(2027, 1, 1);

    @Mock
    SchedulingRepository repository;

    SchedulingService service;

    @BeforeEach
    void init() {
        Clock clock = Clock.fixed(TODAY.atStartOfDay().toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
        service = new SchedulingService(repository, clock);
    }

    @Test
    void findAll() {
        when(repository.findAllByOrderByStartDateAsc())
                .thenReturn(List.of(new Scheduling("JAVA", LocalDate.of(2027, 2, 1))));

        assertThat(service.findAll())
                .extracting(SchedulingDto::code)
                .containsExactly("JAVA");
    }

    @Test
    void findNextByCode() {
        when(repository.findFirstByCodeAndStartDateGreaterThanEqualOrderByStartDateAsc("JAVA", TODAY))
                .thenReturn(Optional.of(new Scheduling("JAVA", LocalDate.of(2027, 2, 1))));

        assertThat(service.findNextByCode("JAVA").startDate()).isEqualTo(LocalDate.of(2027, 2, 1));
    }

    @Test
    void findNextByCodeNotFound() {
        when(repository.findFirstByCodeAndStartDateGreaterThanEqualOrderByStartDateAsc("JAVA", TODAY))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findNextByCode("JAVA"))
                .isInstanceOf(SchedulingNotFoundException.class)
                .hasMessageContaining("JAVA");
    }
}
