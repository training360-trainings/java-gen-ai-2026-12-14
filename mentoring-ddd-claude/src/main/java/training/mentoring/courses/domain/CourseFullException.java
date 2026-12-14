package training.mentoring.courses.domain;

public class CourseFullException extends RuntimeException {

    public CourseFullException(CourseCode code) {
        super("Course is full: " + code);
    }
}
