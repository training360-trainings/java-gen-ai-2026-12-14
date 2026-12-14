package trainings.schedulings;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SchedulingService {

    private final SchedulingRepository schedulingRepository;

    private final Clock clock;

    public List<SchedulingDto> findAll() {
        return schedulingRepository.findAllByOrderByStartDateAsc().stream()
                .map(SchedulingDto::from)
                .toList();
    }

    public SchedulingDto findNextByCode(String code) {
        return schedulingRepository
                .findFirstByCodeAndStartDateGreaterThanEqualOrderByStartDateAsc(code, LocalDate.now(clock))
                .map(SchedulingDto::from)
                .orElseThrow(() -> new SchedulingNotFoundException(code));
    }
}
