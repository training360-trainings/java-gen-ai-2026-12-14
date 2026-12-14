package training.mentoring.courses.persistence;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import training.mentoring.courses.domain.Course;
import training.mentoring.courses.domain.CourseCode;

/**
 * Verifies optimistic locking with two concurrent transactions against the real database.
 * <p>
 * The test needs committed transactions, so it does not run in a rolled back test transaction.
 * It only creates and deletes its own course to leave the rest of the database untouched.
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(JpaCourseRepositoryAdapter.class)
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class CourseOptimisticLockingIntegrationTest {

    private static final CourseCode CODE = new CourseCode("OPTIMISTIC-LOCKING-TEST");

    private static final LocalDate TODAY = LocalDate.of(2026, 11, 28);

    @Autowired
    JpaCourseRepositoryAdapter adapter;

    @Autowired
    CourseJpaRepository jpaRepository;

    @Autowired
    PlatformTransactionManager transactionManager;

    TransactionTemplate tx;

    TransactionTemplate otherTx;

    @BeforeEach
    void setUp() {
        tx = new TransactionTemplate(transactionManager);
        otherTx = new TransactionTemplate(transactionManager);
        otherTx.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        deleteTestCourse();
        tx.executeWithoutResult(_ -> adapter.save(Course.announce(CODE, "Java basics", 10)));
    }

    @AfterEach
    void deleteTestCourse() {
        tx.executeWithoutResult(_ -> jpaRepository.findByCode(CODE.value()).ifPresent(jpaRepository::delete));
    }

    @Test
    void concurrentModificationIsDetected() {
        assertThatThrownBy(() -> tx.executeWithoutResult(_ -> {
            Course first = adapter.findByCode(CODE).orElseThrow();

            otherTx.executeWithoutResult(_ -> {
                Course second = adapter.findByCode(CODE).orElseThrow();
                second.enroll(1L, TODAY);
                adapter.save(second);
            });

            first.enroll(2L, TODAY);
            adapter.save(first);
        })).isInstanceOf(OptimisticLockingFailureException.class);
    }
}
