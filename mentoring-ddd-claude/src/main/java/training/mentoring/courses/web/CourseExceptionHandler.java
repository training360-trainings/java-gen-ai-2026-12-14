package training.mentoring.courses.web;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import training.mentoring.courses.application.CourseCodeAlreadyTakenException;
import training.mentoring.courses.application.CourseNotFoundException;
import training.mentoring.courses.application.UnknownEmployeeException;
import training.mentoring.courses.domain.AlreadyEnrolledException;
import training.mentoring.courses.domain.CourseFullException;

@RestControllerAdvice(assignableTypes = CourseController.class)
public class CourseExceptionHandler {

    @ExceptionHandler(CourseNotFoundException.class)
    public ProblemDetail handleNotFound(CourseNotFoundException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler({CourseFullException.class, AlreadyEnrolledException.class,
            CourseCodeAlreadyTakenException.class})
    public ProblemDetail handleConflict(RuntimeException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler({OptimisticLockingFailureException.class, DataIntegrityViolationException.class})
    public ProblemDetail handleConcurrentModification(RuntimeException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                "The course was modified concurrently, please try again");
    }

    @ExceptionHandler(UnknownEmployeeException.class)
    public ProblemDetail handleUnknownEmployee(UnknownEmployeeException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_CONTENT, e.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail handleInvalid(IllegalArgumentException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage());
    }
}
