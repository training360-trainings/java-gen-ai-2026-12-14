package training.mentoring.courses.application;

public class CourseNotFoundException extends RuntimeException {

    public CourseNotFoundException(String code) {
        super("Course not found with code: " + code);
    }
}
