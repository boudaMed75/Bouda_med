package bouda.med.company.services.auth;

import lombok.Builder;
import lombok.Data;

/**
 * Security metrics response DTO
 */
@Data
@Builder
public class SecurityMetricsResponse {
    private long totalActiveSessions;
    private long totalActiveTokens;
    private java.time.Instant lastLogin;
    private java.util.List<String> recentDevices;
    private java.util.List<SecurityEvent> recentSecurityEvents;

    @Data
    @Builder
    public static class SecurityEvent {
        private String type; // LOGIN, LOGOUT, TOKEN_REFRESH, REUSE_DETECTED, etc.
        private java.time.Instant timestamp;
        private String deviceFingerprint;
        private String ipAddress;
        private String description;
    }
}