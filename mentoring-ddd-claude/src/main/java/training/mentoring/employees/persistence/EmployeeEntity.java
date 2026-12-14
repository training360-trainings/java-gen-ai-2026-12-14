package training.mentoring.employees.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import training.mentoring.employees.domain.Employee;

/**
 * JPA entity of the employees table, mapped to and from the {@link Employee} domain aggregate.
 */
@Entity
@Table(name = "employees")
class EmployeeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false)
    private String name;

    protected EmployeeEntity() {
        // for JPA
    }

    EmployeeEntity(Long id, String name) {
        this.id = id;
        this.name = name;
    }

    static EmployeeEntity fromDomain(Employee employee) {
        return new EmployeeEntity(employee.getId().orElse(null), employee.getName());
    }

    Employee toDomain() {
        return Employee.restore(id, name);
    }

    Long getId() {
        return id;
    }

    String getName() {
        return name;
    }
}
