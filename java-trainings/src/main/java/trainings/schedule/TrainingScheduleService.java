package trainings.schedule;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.concurrent.ThreadLocalRandom;

@Service
@Slf4j
public class TrainingScheduleService {

    private static final int MAX_DAYS_AHEAD = 90;

    private final Clock clock;

    public TrainingScheduleService() {
        this(Clock.systemDefaultZone());
    }

    TrainingScheduleService(Clock clock) {
        this.clock = clock;
    }

    /**
     * Returns the date of the next session of the given training.
     * Mock implementation: a random date within the next {@value #MAX_DAYS_AHEAD} days.
     */
    @Tool(description = "Returns the date of the next session of a training, identified by its training code (e.g. JAVA-SPRINGAI)")
    public LocalDate getNextTrainingDate(
            @ToolParam(description = "The code of the training, e.g. JAVA-SPRINGAI") String trainingCode) {
        log.info("Next training date requested for code: {}", trainingCode);
        if (trainingCode == null || trainingCode.isBlank()) {
            throw new IllegalArgumentException("Training code must not be blank");
        }

        int daysAhead = ThreadLocalRandom.current().nextInt(1, MAX_DAYS_AHEAD + 1);
        LocalDate nextDate = LocalDate.now(clock).plusDays(daysAhead);

        log.info("Next date of training {}: {}", trainingCode, nextDate);
        return nextDate;
    }
}
