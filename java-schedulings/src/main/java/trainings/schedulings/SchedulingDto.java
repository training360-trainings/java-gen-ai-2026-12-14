package trainings.schedulings;

import java.time.LocalDate;

public record SchedulingDto(Long id, String code, LocalDate startDate) {

    public static SchedulingDto from(Scheduling scheduling) {
        return new SchedulingDto(scheduling.getId(), scheduling.getCode(), scheduling.getStartDate());
    }
}
