package training.mentoring.courses.domain;

public class AlreadyEnrolledException extends RuntimeException {

    public AlreadyEnrolledException(CourseCode code, long employeeId) {
        super("Employee with id %d is already enrolled to course: %s".formatted(employeeId, code));
    }
}
