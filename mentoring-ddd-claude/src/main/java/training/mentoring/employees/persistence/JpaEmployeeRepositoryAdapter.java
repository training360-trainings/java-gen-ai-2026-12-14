package training.mentoring.employees.persistence;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

import training.mentoring.employees.domain.Employee;
import training.mentoring.employees.domain.EmployeeRepository;

/**
 * Persistence adapter: implements the domain {@link EmployeeRepository} with Spring Data JPA.
 */
@Component
class JpaEmployeeRepositoryAdapter implements EmployeeRepository {

    private final EmployeeJpaRepository jpaRepository;

    JpaEmployeeRepositoryAdapter(EmployeeJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Employee save(Employee employee) {
        return jpaRepository.save(EmployeeEntity.fromDomain(employee)).toDomain();
    }

    @Override
    public Optional<Employee> findById(long id) {
        return jpaRepository.findById(id).map(EmployeeEntity::toDomain);
    }

    @Override
    public List<Employee> findAllOrderedByName() {
        return jpaRepository.findAllByOrderByNameAsc().stream()
                .map(EmployeeEntity::toDomain)
                .toList();
    }

    @Override
    public boolean existsById(long id) {
        return jpaRepository.existsById(id);
    }
}
