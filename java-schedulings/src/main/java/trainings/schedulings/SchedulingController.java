package trainings.schedulings;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/schedulings")
@RequiredArgsConstructor
public class SchedulingController {

    private final SchedulingService schedulingService;

    @GetMapping
    public List<SchedulingDto> findAll() {
        return schedulingService.findAll();
    }

    @GetMapping("/{code}/next")
    public SchedulingDto findNextByCode(@PathVariable String code) {
        return schedulingService.findNextByCode(code);
    }

    @ExceptionHandler(SchedulingNotFoundException.class)
    public ProblemDetail handleNotFound(SchedulingNotFoundException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }
}
