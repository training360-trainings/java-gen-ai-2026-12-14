package training.mentoring.employees.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.jdbc.Sql;

import training.mentoring.employees.domain.Employee;

/**
 * Integration test of the persistence adapter against a real PostgreSQL database with the Flyway schema.
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(JpaEmployeeRepositoryAdapter.class)
@Sql("/clean-database.sql")
class JpaEmployeeRepositoryAdapterIntegrationTest {

    @Autowired
    JpaEmployeeRepositoryAdapter adapter;

    @Autowired
    TestEntityManager entityManager;

    @Test
    void saveAssignsIdentity() {
        Employee saved = adapter.save(Employee.hire("John Doe"));
        entityManager.flush();
        entityManager.clear();

        long id = saved.getId().orElseThrow();
        assertThat(adapter.findById(id))
                .hasValueSatisfying(e -> assertThat(e.getName()).isEqualTo("John Doe"));
        assertThat(adapter.existsById(id)).isTrue();
    }

    @Test
    void findAllOrderedByName() {
        adapter.save(Employee.hire("John Doe"));
        adapter.save(Employee.hire("Jane Doe"));
        entityManager.flush();
        entityManager.clear();

        assertThat(adapter.findAllOrderedByName())
                .extracting(Employee::getName)
                .containsExactly("Jane Doe", "John Doe");
    }
}
