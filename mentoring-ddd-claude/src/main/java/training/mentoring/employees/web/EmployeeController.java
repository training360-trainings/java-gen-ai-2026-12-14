package training.mentoring.employees.web;

import java.net.URI;
import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import training.mentoring.employees.application.EmployeeService;
import training.mentoring.employees.application.EmployeeView;
import training.mentoring.employees.application.HireEmployeeCommand;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @PostMapping
    public ResponseEntity<EmployeeView> hire(@Valid @RequestBody HireEmployeeCommand command) {
        EmployeeView employee = employeeService.hire(command);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(employee.id())
                .toUri();
        return ResponseEntity.created(location).body(employee);
    }

    @GetMapping
    public List<EmployeeView> findAll() {
        return employeeService.findAll();
    }

    @GetMapping("/{id}")
    public EmployeeView findById(@PathVariable long id) {
        return employeeService.findById(id);
    }
}
