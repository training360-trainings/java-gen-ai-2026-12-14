package training.mentoring.employees.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.modulith.test.ApplicationModuleTest;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.Transactional;

/**
 * Integration test of the employees module driven through its primary port, the {@link EmployeeService}.
 */
@ApplicationModuleTest
@Sql("/clean-database.sql")
@Transactional
class EmployeeServiceIntegrationTest {

    @Autowired
    EmployeeService employeeService;

    @Test
    void hireEmployee() {
        EmployeeView hired = employeeService.hire(new HireEmployeeCommand("John Doe"));

        assertThat(employeeService.findById(hired.id()))
                .isEqualTo(new EmployeeView(hired.id(), "John Doe"));
    }

    @Test
    void listEmployeesOrderedByName() {
        employeeService.hire(new HireEmployeeCommand("John Doe"));
        employeeService.hire(new HireEmployeeCommand("Jane Doe"));

        assertThat(employeeService.findAll())
                .extracting(EmployeeView::name)
                .containsExactly("Jane Doe", "John Doe");
    }

    @Test
    void unknownEmployee() {
        assertThatThrownBy(() -> employeeService.findById(-1L))
                .isInstanceOf(EmployeeNotFoundException.class);
    }

    @Test
    void isEmployed() {
        EmployeeView hired = employeeService.hire(new HireEmployeeCommand("John Doe"));

        assertThat(employeeService.isEmployed(hired.id())).isTrue();
        assertThat(employeeService.isEmployed(-1L)).isFalse();
    }
}
