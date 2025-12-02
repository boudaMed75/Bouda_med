package bouda.med.company.services.auth;

import lombok.Builder;
import lombok.Data;

/**
 * Active sessions response DTO
 */
@Data
@Builder
public class ActiveSessionsResponse {
    private java.util.List<SessionInfo> sessions;

    @Data
    @Builder
    public static class SessionInfo {
        private String jti;
        private String deviceFingerprint;
        private String ipAddress;
        private String userAgent;
        private java.time.Instant createdAt;
        private java.time.Instant lastUsedAt;
        private int useCount;
        private boolean current;
    }
}