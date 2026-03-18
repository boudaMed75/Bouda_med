package bouda.med.company.DTO.workflow.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Response DTO for session status
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SessionStatusResponse {

    private String sessionId;
    private String currentStep;
    private LocalDateTime createdAt;
    private LocalDateTime lastUpdated;
    private Map<String, Object> projectData;
    private Boolean hasModules;
    private Boolean hasSupervisorAssignments;
    private Boolean hasMeetingConfiguration;
    private Boolean hasManagerDesignation;
    private Boolean readyToFinalize;
    private Boolean isCompleted;
    private String projectId;
    private String lastError;
}
