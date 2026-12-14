package training.mentoring.employees.persistence;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

interface EmployeeJpaRepository extends JpaRepository<EmployeeEntity, Long> {

    List<EmployeeEntity> findAllByOrderByNameAsc();
}
