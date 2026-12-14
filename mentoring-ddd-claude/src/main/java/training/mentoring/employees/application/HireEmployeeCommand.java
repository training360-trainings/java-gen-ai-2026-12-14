package training.mentoring.employees.application;

import jakarta.validation.constraints.NotBlank;

public record HireEmployeeCommand(@NotBlank String name) {
}
