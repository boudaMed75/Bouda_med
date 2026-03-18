package bouda.med.company.DTO.workflow.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Response DTO for active sessions list
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ActiveSessionsResponse {

    private List<SessionSummary> activeSessions;
    private Integer count;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SessionSummary {
        private String sessionId;
        private String currentStep;
        private LocalDateTime createdAt;
        private LocalDateTime lastUpdated;
        private String projectName;
    }
}
