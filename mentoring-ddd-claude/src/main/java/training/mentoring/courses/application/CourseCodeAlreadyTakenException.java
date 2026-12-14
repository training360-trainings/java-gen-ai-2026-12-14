package training.mentoring.courses.application;

public class CourseCodeAlreadyTakenException extends RuntimeException {

    public CourseCodeAlreadyTakenException(String code) {
        super("Course already exists with code: " + code);
    }
}
