package bouda.med.company.DTO.workflow.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * Response DTO for session preview
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SessionPreviewResponse {

    private String sessionId;
    private String currentStep;
    private Map<String, Object> projectData;
    private Map<String, Object> modulesData;
    private Map<String, Object> supervisorAssignments;
    private Map<String, Object> meetingConfiguration;
    private Map<String, Object> managerDesignation;
}
