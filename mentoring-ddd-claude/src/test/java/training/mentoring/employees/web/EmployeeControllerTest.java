package training.mentoring.employees.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import training.mentoring.employees.application.EmployeeNotFoundException;
import training.mentoring.employees.application.EmployeeService;
import training.mentoring.employees.application.EmployeeView;
import training.mentoring.employees.application.HireEmployeeCommand;

/**
 * Tests the REST adapter of the employees module in isolation, with a mocked application service.
 */
@WebMvcTest(EmployeeController.class)
class EmployeeControllerTest {

    @Autowired
    MockMvcTester mvc;

    @MockitoBean
    EmployeeService employeeService;

    @Test
    void hire() {
        when(employeeService.hire(any())).thenReturn(new EmployeeView(1L, "John Doe"));

        assertThat(mvc.post().uri("/api/employees").contentType(MediaType.APPLICATION_JSON).content("""
                {"name": "John Doe"}"""))
                .hasStatus(HttpStatus.CREATED)
                .hasHeader("Location", "http://localhost/api/employees/1")
                .bodyJson().isLenientlyEqualTo("""
                        {"id": 1, "name": "John Doe"}""");
        verify(employeeService).hire(new HireEmployeeCommand("John Doe"));
    }

    @Test
    void hireWithBlankName() {
        assertThat(mvc.post().uri("/api/employees").contentType(MediaType.APPLICATION_JSON).content("""
                {"name": " "}"""))
                .hasStatus(HttpStatus.BAD_REQUEST);
        verifyNoInteractions(employeeService);
    }

    @Test
    void findAll() {
        when(employeeService.findAll()).thenReturn(List.of(new EmployeeView(1L, "John Doe")));

        assertThat(mvc.get().uri("/api/employees"))
                .hasStatusOk()
                .bodyJson().isLenientlyEqualTo("""
                        [{"id": 1, "name": "John Doe"}]""");
    }

    @Test
    void findById() {
        when(employeeService.findById(1L)).thenReturn(new EmployeeView(1L, "John Doe"));

        assertThat(mvc.get().uri("/api/employees/1"))
                .hasStatusOk()
                .bodyJson().isLenientlyEqualTo("""
                        {"id": 1, "name": "John Doe"}""");
    }

    @Test
    void findByUnknownId() {
        when(employeeService.findById(99L)).thenThrow(new EmployeeNotFoundException(99L));

        assertThat(mvc.get().uri("/api/employees/99"))
                .hasStatus(HttpStatus.NOT_FOUND)
                .bodyJson().extractingPath("$.detail").isEqualTo("Employee not found with id: 99");
    }
}
