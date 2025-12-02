package bouda.med.company.services.security;

import bouda.med.company.config.security.JwtProperties;
import bouda.med.company.token.Token;
import bouda.med.company.token.TokenType;
import bouda.med.company.user.TokenDao;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

/**
 * Token security management service for enterprise-grade token lifecycle.
 * Handles cleanup, monitoring, and security enforcement.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class TokenSecurityService {

    private final TokenDao tokenRepository;
    private final JwtProperties jwtProperties;
    private final Clock clock = Clock.systemUTC();

    /**
     * Scheduled task to clean up expired tokens
     * Runs every hour
     */
    @Scheduled(fixedRate = 3600000) // 1 hour
    @Transactional
    public void cleanupExpiredTokens() {
        log.debug("Starting expired token cleanup");
        
        Instant now = clock.instant();
        int markedExpired = tokenRepository.markExpiredTokens(now);
        
        if (markedExpired > 0) {
            log.info("Marked {} tokens as expired", markedExpired);
        }
    }

    /**
     * Scheduled task to delete old revoked tokens
     * Runs daily at 2 AM
     */
    @Scheduled(cron = "0 0 2 * * *")
    @Transactional
    public void cleanupOldRevokedTokens() {
        log.debug("Starting old revoked token cleanup");
        
        // Delete revoked tokens older than 30 days
        Instant cutoffDate = clock.instant().minusSeconds(30 * 24 * 60 * 60);
        int deletedTokens = tokenRepository.deleteOldRevokedTokens(cutoffDate);
        
        if (deletedTokens > 0) {
            log.info("Deleted {} old revoked tokens", deletedTokens);
        }
    }

    /**
     * Revoke all tokens in a token family (security incident response)
     */
    @Transactional
    public int revokeTokenFamily(String tokenFamily, String reason) {
        log.warn("Revoking token family {} - Reason: {}", tokenFamily, reason);
        
        int revokedCount = tokenRepository.revokeAllByTokenFamily(tokenFamily, clock.instant());
        
        log.warn("Revoked {} tokens in family {}", revokedCount, tokenFamily);
        
        // TODO: Send security alert
        // securityAlertService.sendTokenFamilyRevokedAlert(tokenFamily, revokedCount, reason);
        
        return revokedCount;
    }

    /**
     * Revoke all tokens for a user (account compromise response)
     */
    @Transactional
    public int revokeAllUserTokens(String userId, String reason) {
        log.warn("Revoking all tokens for user {} - Reason: {}", userId, reason);
        
        int revokedCount = tokenRepository.revokeAllByUser(userId, clock.instant());
        
        log.warn("Revoked {} tokens for user {}", revokedCount, userId);
        
        // TODO: Send security alert
        // securityAlertService.sendUserTokensRevokedAlert(userId, revokedCount, reason);
        
        return revokedCount;
    }

    /**
     * Revoke tokens for specific device (device compromise response)
     */
    @Transactional
    public int revokeDeviceTokens(String userId, String deviceFingerprint, String reason) {
        log.warn("Revoking tokens for user {} device {} - Reason: {}", 
                userId, deviceFingerprint, reason);
        
        int revokedCount = tokenRepository.revokeAllByUserAndDevice(
                userId, deviceFingerprint, clock.instant());
        
        log.warn("Revoked {} tokens for user {} on device {}", 
                revokedCount, userId, deviceFingerprint);
        
        return revokedCount;
    }

    /**
     * Detect suspicious token usage patterns
     */
    @Scheduled(fixedRate = 300000) // 5 minutes
    @Transactional(readOnly = true)
    public void detectSuspiciousActivity() {
        log.debug("Running suspicious activity detection");
        
        // Detect users with excessive concurrent tokens
        detectExcessiveTokens();
        
        // Detect rapid token creation patterns
        detectRapidTokenCreation();
        
        // TODO: Implement more detection algorithms
    }

    /**
     * Detect users with excessive concurrent tokens
     */
    private void detectExcessiveTokens() {
        // This is a simplified implementation
        // In production, you'd want more sophisticated detection
        long maxAllowedTokens = jwtProperties.getRefreshToken().getMaxConcurrentTokens() * 2;
        
        // TODO: Implement query to find users with excessive tokens
        // and take appropriate action
    }

    /**
     * Detect rapid token creation (possible abuse)
     */
    private void detectRapidTokenCreation() {
        Instant recentThreshold = clock.instant().minusSeconds(300); // 5 minutes ago
        
        // TODO: Implement logic to detect users creating tokens too rapidly
        // This could indicate credential stuffing or other attacks
    }

    /**
     * Get security metrics for monitoring
     */
    @Transactional(readOnly = true)
    public SecurityMetrics getSecurityMetrics() {
        Instant now = clock.instant();
        Instant oneDayAgo = now.minusSeconds(24 * 60 * 60);
        
        // TODO: Implement proper metrics collection
        return SecurityMetrics.builder()
                .timestamp(now)
                .totalActiveTokens(0L) // TODO: count active tokens
                .totalRevokedToday(0L) // TODO: count revoked tokens today
                .totalExpiredToday(0L) // TODO: count expired tokens today
                .uniqueActiveUsers(0L) // TODO: count unique active users
                .build();
    }

    /**
     * Force token validation for a specific user (manual security action)
     */
    @Transactional
    public void forceTokenValidation(String userId) {
        log.info("Forcing token validation for user {}", userId);
        
        List<Token> userTokens = tokenRepository.findAllValidTokenByUser(userId);
        
        for (Token token : userTokens) {
            // Check if token should be expired based on current time
            if (token.isExpiredByTime()) {
                token.expire();
                tokenRepository.save(token);
                log.debug("Expired token {} for user {}", token.getJti(), userId);
            }
        }
    }

    /**
     * Security metrics data class
     */
    public static class SecurityMetrics {
        private final Instant timestamp;
        private final long totalActiveTokens;
        private final long totalRevokedToday;
        private final long totalExpiredToday;
        private final long uniqueActiveUsers;

        private SecurityMetrics(Builder builder) {
            this.timestamp = builder.timestamp;
            this.totalActiveTokens = builder.totalActiveTokens;
            this.totalRevokedToday = builder.totalRevokedToday;
            this.totalExpiredToday = builder.totalExpiredToday;
            this.uniqueActiveUsers = builder.uniqueActiveUsers;
        }

        public static Builder builder() {
            return new Builder();
        }

        // Getters
        public Instant getTimestamp() { return timestamp; }
        public long getTotalActiveTokens() { return totalActiveTokens; }
        public long getTotalRevokedToday() { return totalRevokedToday; }
        public long getTotalExpiredToday() { return totalExpiredToday; }
        public long getUniqueActiveUsers() { return uniqueActiveUsers; }

        public static class Builder {
            private Instant timestamp;
            private long totalActiveTokens;
            private long totalRevokedToday;
            private long totalExpiredToday;
            private long uniqueActiveUsers;

            public Builder timestamp(Instant timestamp) {
                this.timestamp = timestamp;
                return this;
            }

            public Builder totalActiveTokens(long totalActiveTokens) {
                this.totalActiveTokens = totalActiveTokens;
                return this;
            }

            public Builder totalRevokedToday(long totalRevokedToday) {
                this.totalRevokedToday = totalRevokedToday;
                return this;
            }

            public Builder totalExpiredToday(long totalExpiredToday) {
                this.totalExpiredToday = totalExpiredToday;
                return this;
            }

            public Builder uniqueActiveUsers(long uniqueActiveUsers) {
                this.uniqueActiveUsers = uniqueActiveUsers;
                return this;
            }

            public SecurityMetrics build() {
                return new SecurityMetrics(this);
            }
        }
    }
}