package training.mentoring.employees.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class EmployeeTest {

    @Test
    void hire() {
        Employee employee = Employee.hire(" John Doe ");

        assertThat(employee.getName()).isEqualTo("John Doe");
        assertThat(employee.getId()).isEmpty();
    }

    @Test
    void hireWithBlankName() {
        assertThatThrownBy(() -> Employee.hire(" "))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void restore() {
        Employee employee = Employee.restore(1L, "John Doe");

        assertThat(employee.getId()).contains(1L);
        assertThat(employee.getName()).isEqualTo("John Doe");
    }
}
