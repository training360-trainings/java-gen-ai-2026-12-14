package training.mentoring.employees.domain;

import java.util.List;
import java.util.Optional;

import org.jmolecules.architecture.hexagonal.SecondaryPort;
import org.jmolecules.ddd.annotation.Repository;

/**
 * Repository of the {@link Employee} aggregates. Secondary port: technology independent, implemented by the
 * persistence adapter (secondary adapter).
 */
@Repository
@SecondaryPort
public interface EmployeeRepository {

    /**
     * Saves the employee, and returns it with its assigned identifier.
     */
    Employee save(Employee employee);

    Optional<Employee> findById(long id);

    List<Employee> findAllOrderedByName();

    boolean existsById(long id);
}
