package training.mentoring.courses.application;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import training.mentoring.courses.domain.CourseCode;

public record AnnounceCourseCommand(
        @NotBlank @Size(min = CourseCode.MIN_LENGTH, max = 50) String code,
        @NotBlank String title,
        @NotNull @Positive Integer maxParticipants) {
}
