package training.mentoring.employees.application;

import training.mentoring.employees.domain.Employee;

public record EmployeeView(long id, String name) {

    static EmployeeView of(Employee employee) {
        return new EmployeeView(employee.getId().orElseThrow(), employee.getName());
    }
}
