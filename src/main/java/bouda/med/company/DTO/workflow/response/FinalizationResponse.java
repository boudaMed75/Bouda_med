package bouda.med.company.DTO.workflow.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * Response DTO for workflow finalization
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FinalizationResponse {

    private String sessionId;
    private String projectId;
    private String message;
    private String currentStep;
    private Map<String, Object> results;
}
