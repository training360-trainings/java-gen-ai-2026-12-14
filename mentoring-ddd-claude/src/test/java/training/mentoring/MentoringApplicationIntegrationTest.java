package training.mentoring;

import static org.assertj.core.api.Assertions.assertThat;

import com.jayway.jsonpath.JsonPath;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;
import org.springframework.transaction.annotation.Transactional;

/**
 * End-to-end smoke tests through the REST API with the whole application and a real database.
 * Verifies the wiring of the modules; the business scenarios are covered by the service tests.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Sql("/clean-database.sql")
@Transactional
class MentoringApplicationIntegrationTest {

    @Autowired
    MockMvcTester mvc;

    @Test
    void employeeEnrollsToCourse() throws Exception {
        long employeeId = hireEmployee("John Doe");
        announceCourse("JAVA-01", 10);

        assertThat(post("/api/courses/JAVA-01/enrollments", """
                {"employeeId": %d}""".formatted(employeeId)))
                .hasStatus(HttpStatus.CREATED);

        assertThat(mvc.get().uri("/api/courses/JAVA-01"))
                .hasStatusOk()
                .bodyJson().isLenientlyEqualTo("""
                        {"code": "JAVA-01", "freePlaces": 9, "enrollments": [{"employeeId": %d}]}"""
                        .formatted(employeeId));
    }

    @Test
    void unknownEmployeeCannotEnroll() {
        announceCourse("JAVA-01", 10);

        assertThat(post("/api/courses/JAVA-01/enrollments", """
                {"employeeId": -1}"""))
                .hasStatus(HttpStatus.UNPROCESSABLE_CONTENT);
    }

    private long hireEmployee(String name) throws Exception {
        MvcTestResult result = post("/api/employees", """
                {"name": "%s"}""".formatted(name)).exchange();
        assertThat(result).hasStatus(HttpStatus.CREATED);
        Number id = JsonPath.read(result.getResponse().getContentAsString(), "$.id");
        return id.longValue();
    }

    private void announceCourse(String code, int maxParticipants) {
        assertThat(post("/api/courses", """
                {"code": "%s", "title": "Course %s", "maxParticipants": %d}"""
                .formatted(code, code, maxParticipants)))
                .hasStatus(HttpStatus.CREATED);
    }

    private MockMvcTester.MockMvcRequestBuilder post(String uri, String json) {
        return mvc.post().uri(uri).contentType(MediaType.APPLICATION_JSON).content(json);
    }
}
