package training.mentoring.courses.application;

import jakarta.validation.constraints.NotNull;

public record EnrollCommand(@NotNull Long employeeId) {
}
