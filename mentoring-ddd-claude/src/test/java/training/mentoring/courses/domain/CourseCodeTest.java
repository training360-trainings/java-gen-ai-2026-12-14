package training.mentoring.courses.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class CourseCodeTest {

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "J", " J "})
    void tooShortCode(String value) {
        assertThatThrownBy(() -> new CourseCode(value))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @ParameterizedTest
    @ValueSource(strings = {"JA", " JAVA-01 "})
    void validCode(String value) {
        assertThat(new CourseCode(value).value()).isEqualTo(value.strip());
    }
}
