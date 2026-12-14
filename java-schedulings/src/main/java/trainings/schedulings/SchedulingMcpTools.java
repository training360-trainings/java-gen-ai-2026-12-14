package trainings.schedulings;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpTool.McpAnnotations;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class SchedulingMcpTools {

    private final SchedulingService schedulingService;

    @McpTool(name = "find_all_schedulings",
            title = "Find all schedulings",
            description = "Lists all training schedulings (id, training code, start date), ordered by start date.",
            annotations = @McpAnnotations(readOnlyHint = true, destructiveHint = false,
                    idempotentHint = true, openWorldHint = false))
    public List<SchedulingDto> findAll() {
        return schedulingService.findAll();
    }

    @McpTool(name = "find_next_scheduling",
            title = "Find next scheduling",
            description = "Returns the next upcoming scheduling (start date today or later) of the training with the given code.",
            annotations = @McpAnnotations(readOnlyHint = true, destructiveHint = false,
                    idempotentHint = true, openWorldHint = false))
    public SchedulingDto findNextByCode(
            @McpToolParam(description = "The code of the training, e.g. JAVA-LANG", required = true) String code) {
        return schedulingService.findNextByCode(code);
    }
}
