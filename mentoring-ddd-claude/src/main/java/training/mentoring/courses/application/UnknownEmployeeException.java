package training.mentoring.courses.application;

public class UnknownEmployeeException extends RuntimeException {

    public UnknownEmployeeException(long employeeId) {
        super("No employee is employed with id: " + employeeId);
    }
}
