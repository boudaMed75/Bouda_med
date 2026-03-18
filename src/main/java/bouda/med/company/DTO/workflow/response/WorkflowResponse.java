package bouda.med.company.DTO.workflow.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * Generic response DTO for workflow operations
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkflowResponse {

    private String sessionId;
    private String message;
    private String currentStep;
    private String nextStep;
    private Map<String, Object> data;
}
