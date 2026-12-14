package training.mentoring.employees;

/**
 * Public API of the employees module, used by other modules.
 */
public interface EmployeeLookup {

    boolean isEmployed(long employeeId);
}
