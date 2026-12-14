package training.mentoring.courses.application;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

import org.jmolecules.architecture.hexagonal.PrimaryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import training.mentoring.courses.application.CourseViews.CourseDetailsView;
import training.mentoring.courses.application.CourseViews.CourseSummaryView;
import training.mentoring.courses.application.CourseViews.EnrollmentView;
import training.mentoring.courses.domain.Course;
import training.mentoring.courses.domain.CourseCode;
import training.mentoring.courses.domain.CourseRepository;
import training.mentoring.courses.domain.Enrollment;
import training.mentoring.employees.EmployeeLookup;

@Service
@PrimaryPort
@Transactional(readOnly = true)
public class CourseService {

    private final CourseRepository courseRepository;

    private final EmployeeLookup employeeLookup;

    private final Clock clock;

    public CourseService(CourseRepository courseRepository, EmployeeLookup employeeLookup, Clock clock) {
        this.courseRepository = courseRepository;
        this.employeeLookup = employeeLookup;
        this.clock = clock;
    }

    @Transactional
    public CourseDetailsView announce(AnnounceCourseCommand command) {
        CourseCode code = new CourseCode(command.code());
        if (courseRepository.existsByCode(code)) {
            throw new CourseCodeAlreadyTakenException(code.value());
        }
        Course course = Course.announce(code, command.title(), command.maxParticipants());
        courseRepository.save(course);
        return CourseDetailsView.of(course);
    }

    public List<CourseSummaryView> findAll() {
        return courseRepository.findAllOrderedByCode().stream()
                .map(CourseSummaryView::of)
                .toList();
    }

    public CourseDetailsView findByCode(String code) {
        return CourseDetailsView.of(loadCourse(code));
    }

    @Transactional
    public EnrollmentView enroll(String code, EnrollCommand command) {
        long employeeId = command.employeeId();
        if (!employeeLookup.isEmployed(employeeId)) {
            throw new UnknownEmployeeException(employeeId);
        }
        Course course = loadCourse(code);
        Enrollment enrollment = course.enroll(employeeId, LocalDate.now(clock));
        courseRepository.save(course);
        return EnrollmentView.of(enrollment);
    }

    private Course loadCourse(String code) {
        return courseRepository.findByCode(new CourseCode(code))
                .orElseThrow(() -> new CourseNotFoundException(code));
    }
}
