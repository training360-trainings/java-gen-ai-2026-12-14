package training.mentoring.employees.domain;

import java.util.Optional;

import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

/**
 * Aggregate root: an employee of the company.
 * <p>
 * The identifier is assigned when the employee is saved for the first time, so a freshly hired
 * employee has no identifier yet. The class is independent of any persistence technology.
 */
@AggregateRoot
public class Employee {

    @Identity
    private final Long id;

    private final String name;

    private Employee(Long id, String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name of the employee must not be blank");
        }
        this.id = id;
        this.name = name.strip();
    }

    public static Employee hire(String name) {
        return new Employee(null, name);
    }

    /**
     * Reconstitutes an already persisted employee, e.g. when it is loaded from a repository.
     */
    public static Employee restore(long id, String name) {
        return new Employee(id, name);
    }

    public Optional<Long> getId() {
        return Optional.ofNullable(id);
    }

    public String getName() {
        return name;
    }
}
