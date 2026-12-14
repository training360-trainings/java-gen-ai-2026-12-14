package training.mentoring.employees.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import training.mentoring.employees.domain.Employee;

class EmployeeEntityTest {

    @Test
    void mapsNewEmployeeWithoutId() {
        EmployeeEntity entity = EmployeeEntity.fromDomain(Employee.hire("John Doe"));

        assertThat(entity.getId()).isNull();
        assertThat(entity.getName()).isEqualTo("John Doe");
    }

    @Test
    void mapsEntityToDomain() {
        Employee employee = new EmployeeEntity(1L, "John Doe").toDomain();

        assertThat(employee.getId()).contains(1L);
        assertThat(employee.getName()).isEqualTo("John Doe");
    }
}
