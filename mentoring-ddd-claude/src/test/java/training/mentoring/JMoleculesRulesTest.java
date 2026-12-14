package training.mentoring;

import static org.assertj.core.api.Assertions.assertThat;

import org.jmolecules.architecture.hexagonal.PrimaryPort;
import org.jmolecules.architecture.hexagonal.SecondaryPort;
import org.jmolecules.archunit.JMoleculesArchitectureRules;
import org.jmolecules.archunit.JMoleculesDddRules;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Repository;
import org.jmolecules.ddd.annotation.ValueObject;
import org.junit.jupiter.api.Test;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;

import training.mentoring.courses.application.CourseService;
import training.mentoring.courses.domain.Course;
import training.mentoring.courses.domain.CourseCode;
import training.mentoring.courses.domain.CourseRepository;
import training.mentoring.employees.application.EmployeeService;
import training.mentoring.employees.domain.Employee;
import training.mentoring.employees.domain.EmployeeRepository;

/**
 * Verifies the DDD building blocks and the layered architecture expressed by jMolecules annotations.
 */
class JMoleculesRulesTest {

    private static final JavaClasses CLASSES = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackagesOf(MentoringApplication.class);

    @Test
    void dddRules() {
        JMoleculesDddRules.all().check(CLASSES);
    }

    @Test
    void layering() {
        JMoleculesArchitectureRules.ensureLayering().check(CLASSES);
    }

    @Test
    void hexagonal() {
        JMoleculesArchitectureRules.ensureHexagonal().check(CLASSES);
    }

    @Test
    void buildingBlocksAreAnnotated() {
        assertThat(namesAnnotatedWith(AggregateRoot.class))
                .containsExactlyInAnyOrder(Course.class.getName(), Employee.class.getName());
        assertThat(namesAnnotatedWith(ValueObject.class))
                .containsExactly(CourseCode.class.getName());
        assertThat(namesAnnotatedWith(Repository.class))
                .containsExactlyInAnyOrder(CourseRepository.class.getName(), EmployeeRepository.class.getName());
        assertThat(namesAnnotatedWith(SecondaryPort.class))
                .containsExactlyInAnyOrder(CourseRepository.class.getName(), EmployeeRepository.class.getName());
        assertThat(namesAnnotatedWith(PrimaryPort.class))
                .containsExactlyInAnyOrder(CourseService.class.getName(), EmployeeService.class.getName());
    }

    private static java.util.List<String> namesAnnotatedWith(Class<? extends java.lang.annotation.Annotation> annotation) {
        return CLASSES.stream()
                .filter(c -> c.isAnnotatedWith(annotation))
                .map(JavaClass::getName)
                .toList();
    }
}
