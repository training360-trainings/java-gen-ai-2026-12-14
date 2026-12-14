/**
 * Courses module: announced internal courses and the enrollments of the employees.
 * <p>
 * Depends on the public API of the employees module only.
 */
@ApplicationModule(displayName = "Courses", allowedDependencies = "employees")
package training.mentoring.courses;

import org.springframework.modulith.ApplicationModule;
