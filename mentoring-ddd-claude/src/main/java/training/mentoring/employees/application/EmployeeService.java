package training.mentoring.employees.application;

import java.util.List;

import org.jmolecules.architecture.hexagonal.PrimaryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import training.mentoring.employees.EmployeeLookup;
import training.mentoring.employees.domain.Employee;
import training.mentoring.employees.domain.EmployeeRepository;

@Service
@PrimaryPort
@Transactional(readOnly = true)
public class EmployeeService implements EmployeeLookup {

    private final EmployeeRepository employeeRepository;

    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @Transactional
    public EmployeeView hire(HireEmployeeCommand command) {
        Employee employee = employeeRepository.save(Employee.hire(command.name()));
        return EmployeeView.of(employee);
    }

    public List<EmployeeView> findAll() {
        return employeeRepository.findAllOrderedByName().stream()
                .map(EmployeeView::of)
                .toList();
    }

    public EmployeeView findById(long id) {
        return employeeRepository.findById(id)
                .map(EmployeeView::of)
                .orElseThrow(() -> new EmployeeNotFoundException(id));
    }

    @Override
    public boolean isEmployed(long employeeId) {
        return employeeRepository.existsById(employeeId);
    }
}
