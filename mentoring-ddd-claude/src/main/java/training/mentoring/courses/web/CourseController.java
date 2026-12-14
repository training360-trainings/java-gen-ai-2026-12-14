package training.mentoring.courses.web;

import java.net.URI;
import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import training.mentoring.courses.application.AnnounceCourseCommand;
import training.mentoring.courses.application.CourseService;
import training.mentoring.courses.application.CourseViews.CourseDetailsView;
import training.mentoring.courses.application.CourseViews.CourseSummaryView;
import training.mentoring.courses.application.CourseViews.EnrollmentView;
import training.mentoring.courses.application.EnrollCommand;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @PostMapping
    public ResponseEntity<CourseDetailsView> announce(@Valid @RequestBody AnnounceCourseCommand command) {
        CourseDetailsView course = courseService.announce(command);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{code}")
                .buildAndExpand(course.code())
                .toUri();
        return ResponseEntity.created(location).body(course);
    }

    @GetMapping
    public List<CourseSummaryView> findAll() {
        return courseService.findAll();
    }

    @GetMapping("/{code}")
    public CourseDetailsView findByCode(@PathVariable String code) {
        return courseService.findByCode(code);
    }

    @PostMapping("/{code}/enrollments")
    @ResponseStatus(HttpStatus.CREATED)
    public EnrollmentView enroll(@PathVariable String code, @Valid @RequestBody EnrollCommand command) {
        return courseService.enroll(code, command);
    }
}
