package training.mentoring.courses.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * Value object: the unique code of a course, at least two characters long.
 */
@ValueObject
public record CourseCode(String value) {

    public static final int MIN_LENGTH = 2;

    public CourseCode {
        if (value == null || value.strip().length() < MIN_LENGTH) {
            throw new IllegalArgumentException(
                    "Course code must be at least %d characters long".formatted(MIN_LENGTH));
        }
        value = value.strip();
    }

    @Override
    public String toString() {
        return value;
    }
}
