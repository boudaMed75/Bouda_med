package bouda.med.company.services.security;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;

/**
 * Security audit service for comprehensive security event logging.
 * Provides structured logging for security events with proper data masking.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class SecurityAuditService {

    /**
     * Log successful authentication
     */
    public void logSuccessfulAuthentication(String userId, String email, String ipAddress, 
                                          String userAgent, String deviceFingerprint) {
        log.info("SECURITY_EVENT=LOGIN_SUCCESS user_id={} email={} ip={} device={} user_agent=\"{}\"",
                userId,
                maskEmail(email),
                ipAddress,
                deviceFingerprint,
                maskUserAgent(userAgent));
    }

    /**
     * Log failed authentication attempt
     */
    public void logFailedAuthentication(String email, String ipAddress, String userAgent, 
                                      String reason) {
        log.warn("SECURITY_EVENT=LOGIN_FAILED email={} ip={} reason={} user_agent=\"{}\"",
                maskEmail(email),
                ipAddress,
                reason,
                maskUserAgent(userAgent));
    }

    /**
     * Log successful token refresh
     */
    public void logSuccessfulTokenRefresh(String userId, String email, String ipAddress, 
                                        String deviceFingerprint, String oldJti, String newJti) {
        log.info("SECURITY_EVENT=TOKEN_REFRESH_SUCCESS user_id={} email={} ip={} device={} old_jti={} new_jti={}",
                userId,
                maskEmail(email),
                ipAddress,
                deviceFingerprint,
                maskJti(oldJti),
                maskJti(newJti));
    }

    /**
     * Log failed token refresh (potential security incident)
     */
    public void logFailedTokenRefresh(String jti, String ipAddress, String userAgent, String reason) {
        log.warn("SECURITY_EVENT=TOKEN_REFRESH_FAILED jti={} ip={} reason={} user_agent=\"{}\"",
                maskJti(jti),
                ipAddress,
                reason,
                maskUserAgent(userAgent));
    }

    /**
     * Log token reuse detection (security incident)
     */
    public void logTokenReuseDetected(String userId, String jti, String ipAddress, 
                                    String deviceFingerprint, String tokenFamily) {
        log.error("SECURITY_INCIDENT=TOKEN_REUSE_DETECTED user_id={} jti={} ip={} device={} family={}",
                userId,
                maskJti(jti),
                ipAddress,
                deviceFingerprint,
                tokenFamily);
    }

    /**
     * Log token family revocation (security response)
     */
    public void logTokenFamilyRevoked(String tokenFamily, int revokedCount, String reason) {
        log.warn("SECURITY_ACTION=TOKEN_FAMILY_REVOKED family={} revoked_count={} reason={}",
                tokenFamily,
                revokedCount,
                reason);
    }

    /**
     * Log user logout
     */
    public void logUserLogout(String userId, String email, String ipAddress, 
                            String deviceFingerprint, boolean allDevices) {
        log.info("SECURITY_EVENT=LOGOUT user_id={} email={} ip={} device={} all_devices={}",
                userId,
                maskEmail(email),
                ipAddress,
                deviceFingerprint,
                allDevices);
    }

    /**
     * Log unauthorized access attempt
     */
    public void logUnauthorizedAccess(String ipAddress, String userAgent, String requestUri, 
                                    String reason) {
        log.warn("SECURITY_EVENT=UNAUTHORIZED_ACCESS ip={} uri={} reason={} user_agent=\"{}\"",
                ipAddress,
                requestUri,
                reason,
                maskUserAgent(userAgent));
    }

    /**
     * Log access denied (insufficient permissions)
     */
    public void logAccessDenied(String userId, String email, String ipAddress, 
                              String requestUri, String requiredRole) {
        log.warn("SECURITY_EVENT=ACCESS_DENIED user_id={} email={} ip={} uri={} required_role={}",
                userId,
                maskEmail(email),
                ipAddress,
                requestUri,
                requiredRole);
    }

    /**
     * Log suspicious activity detection
     */
    public void logSuspiciousActivity(String userId, String activityType, String description, 
                                    Map<String, Object> metadata) {
        log.warn("SECURITY_INCIDENT=SUSPICIOUS_ACTIVITY user_id={} type={} description=\"{}\" metadata={}",
                userId,
                activityType,
                description,
                metadata);
    }

    /**
     * Log password change
     */
    public void logPasswordChange(String userId, String email, String ipAddress, 
                                String deviceFingerprint) {
        log.info("SECURITY_EVENT=PASSWORD_CHANGED user_id={} email={} ip={} device={}",
                userId,
                maskEmail(email),
                ipAddress,
                deviceFingerprint);
    }

    /**
     * Log account lockout
     */
    public void logAccountLockout(String userId, String email, String reason) {
        log.warn("SECURITY_EVENT=ACCOUNT_LOCKED user_id={} email={} reason={}",
                userId,
                maskEmail(email),
                reason);
    }

    /**
     * Log security configuration change
     */
    public void logSecurityConfigChange(String adminUserId, String configType, 
                                      String oldValue, String newValue) {
        log.info("SECURITY_EVENT=CONFIG_CHANGED admin_user_id={} config_type={} old_value={} new_value={}",
                adminUserId,
                configType,
                maskSensitiveValue(oldValue),
                maskSensitiveValue(newValue));
    }

    /**
     * Log bulk token revocation (admin action)
     */
    public void logBulkTokenRevocation(String adminUserId, String targetUserId, 
                                     int revokedCount, String reason) {
        log.warn("SECURITY_ACTION=BULK_TOKEN_REVOCATION admin_user_id={} target_user_id={} revoked_count={} reason={}",
                adminUserId,
                targetUserId,
                revokedCount,
                reason);
    }

    // PRIVATE HELPER METHODS FOR DATA MASKING

    /**
     * Mask email address for logging (keep domain for debugging)
     */
    private String maskEmail(String email) {
        if (email == null || email.isEmpty()) {
            return "null";
        }
        
        int atIndex = email.indexOf('@');
        if (atIndex <= 0) {
            return "***";
        }
        
        String localPart = email.substring(0, atIndex);
        String domain = email.substring(atIndex);
        
        if (localPart.length() <= 2) {
            return "***" + domain;
        }
        
        return localPart.charAt(0) + "***" + localPart.charAt(localPart.length() - 1) + domain;
    }

    /**
     * Mask JTI for logging (keep first and last 4 characters)
     */
    private String maskJti(String jti) {
        if (jti == null || jti.length() < 8) {
            return "***";
        }
        
        return jti.substring(0, 4) + "***" + jti.substring(jti.length() - 4);
    }

    /**
     * Mask user agent (keep browser info, remove detailed version)
     */
    private String maskUserAgent(String userAgent) {
        if (userAgent == null || userAgent.isEmpty()) {
            return "unknown";
        }
        
        // Simple masking - in production you might want more sophisticated parsing
        if (userAgent.length() > 50) {
            return userAgent.substring(0, 50) + "...";
        }
        
        return userAgent;
    }

    /**
     * Mask sensitive configuration values
     */
    private String maskSensitiveValue(String value) {
        if (value == null || value.isEmpty()) {
            return "null";
        }
        
        // Mask passwords, keys, secrets
        if (value.toLowerCase().contains("password") || 
            value.toLowerCase().contains("secret") || 
            value.toLowerCase().contains("key")) {
            return "***";
        }
        
        return value;
    }

    /**
     * Create structured metadata for complex events
     */
    public static class SecurityEventBuilder {
        private final String eventType;
        private String userId;
        private String email;
        private String ipAddress;
        private String userAgent;
        private String deviceFingerprint;
        private String reason;
        private final Instant timestamp;

        public SecurityEventBuilder(String eventType) {
            this.eventType = eventType;
            this.timestamp = Instant.now();
        }

        public SecurityEventBuilder userId(String userId) {
            this.userId = userId;
            return this;
        }

        public SecurityEventBuilder email(String email) {
            this.email = email;
            return this;
        }

        public SecurityEventBuilder ipAddress(String ipAddress) {
            this.ipAddress = ipAddress;
            return this;
        }

        public SecurityEventBuilder userAgent(String userAgent) {
            this.userAgent = userAgent;
            return this;
        }

        public SecurityEventBuilder deviceFingerprint(String deviceFingerprint) {
            this.deviceFingerprint = deviceFingerprint;
            return this;
        }

        public SecurityEventBuilder reason(String reason) {
            this.reason = reason;
            return this;
        }

        public void log(SecurityAuditService auditService) {
            // This would be used for complex event logging
            // Implementation depends on specific requirements
        }
    }
}