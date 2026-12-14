package training.mentoring.employees.application;

public class EmployeeNotFoundException extends RuntimeException {

    public EmployeeNotFoundException(long id) {
        super("Employee not found with id: " + id);
    }
}
