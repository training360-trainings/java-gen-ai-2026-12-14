package trainings.schedulings;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SchedulingController.class)
class SchedulingControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    SchedulingService service;

    @Test
    void findAll() throws Exception {
        when(service.findAll()).thenReturn(List.of(
                new SchedulingDto(1L, "JAVA", LocalDate.of(2027, 1, 10))));

        mockMvc.perform(get("/api/schedulings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].code").value("JAVA"))
                .andExpect(jsonPath("$[0].startDate").value("2027-01-10"));
    }

    @Test
    void findNextByCode() throws Exception {
        when(service.findNextByCode("JAVA")).thenReturn(
                new SchedulingDto(1L, "JAVA", LocalDate.of(2027, 1, 10)));

        mockMvc.perform(get("/api/schedulings/JAVA/next"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.startDate").value("2027-01-10"));
    }

    @Test
    void findNextByCodeNotFound() throws Exception {
        when(service.findNextByCode("X")).thenThrow(new SchedulingNotFoundException("X"));

        mockMvc.perform(get("/api/schedulings/X/next"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("No upcoming scheduling found with code: X"));
    }
}
