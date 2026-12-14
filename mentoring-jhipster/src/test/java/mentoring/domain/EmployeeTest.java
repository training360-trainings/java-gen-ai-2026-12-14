package mentoring.domain;

import static mentoring.domain.AddressTestSamples.*;
import static mentoring.domain.EmployeeTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.HashSet;
import java.util.Set;
import mentoring.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class EmployeeTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Employee.class);
        Employee employee1 = getEmployeeSample1();
        Employee employee2 = new Employee();
        assertThat(employee1).isNotEqualTo(employee2);

        employee2.setId(employee1.getId());
        assertThat(employee1).isEqualTo(employee2);

        employee2 = getEmployeeSample2();
        assertThat(employee1).isNotEqualTo(employee2);
    }

    @Test
    void addressTest() {
        Employee employee = getEmployeeRandomSampleGenerator();
        Address addressBack = getAddressRandomSampleGenerator();

        employee.addAddress(addressBack);
        assertThat(employee.getAddresses()).containsOnly(addressBack);
        assertThat(addressBack.getEmployee()).isEqualTo(employee);

        employee.removeAddress(addressBack);
        assertThat(employee.getAddresses()).doesNotContain(addressBack);
        assertThat(addressBack.getEmployee()).isNull();

        employee.addresses(new HashSet<>(Set.of(addressBack)));
        assertThat(employee.getAddresses()).containsOnly(addressBack);
        assertThat(addressBack.getEmployee()).isEqualTo(employee);

        employee.setAddresses(new HashSet<>());
        assertThat(employee.getAddresses()).doesNotContain(addressBack);
        assertThat(addressBack.getEmployee()).isNull();
    }
}
