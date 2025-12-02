package bouda.med.company.config.security;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Duration;

/**
 * Enterprise-grade JWT security configuration properties.
 * Supports RS256 asymmetric encryption with key rotation and comprehensive security settings.
 */
@Configuration
@ConfigurationProperties(prefix = "application.security.jwt")
@Data
@Validated
public class JwtProperties {

    /**
     * JWT issuer for token validation
     */
    @NotBlank
    private String issuer = "bouda-med-api";

    /**
     * JWT audience for token validation
     */
    @NotBlank
    private String audience = "bouda-med-client";

    /**
     * Clock skew tolerance in seconds (max acceptable time difference)
     */
    @Min(0)
    private int clockSkewSeconds = 60 * 60;

    /**
     * Access token configuration
     */
    @Valid
    @NotNull
    private AccessToken accessToken = new AccessToken();

    /**
     * Refresh token configuration
     */
    @Valid
    @NotNull
    private RefreshToken refreshToken = new RefreshToken();

    /**
     * RSA key configuration for RS256
     */
    @Valid
    @NotNull
    private RsaKey rsaKey = new RsaKey();

    @Data
    public static class AccessToken {
        /**
         * Access token time-to-live (15 minutes default)
         */
      private Duration ttl = Duration.ofHours(24);

        /**
         * Maximum number of concurrent access tokens per user
         */
        @Min(1)
        private int maxConcurrentTokens = 10;
    }

    @Data
    public static class RefreshToken {
        /**
         * Refresh token time-to-live (7 days default)
         */
        @NotNull
        private Duration ttl = Duration.ofDays(7);

        /**
         * Maximum number of concurrent refresh tokens per user
         */
        @Min(1)
        private int maxConcurrentTokens = 5;

        /**
         * Enable automatic rotation on refresh
         */
        private boolean rotationEnabled = true;

        /**
         * Enable reuse detection (security feature)
         */
        private boolean reuseDetectionEnabled = true;

        /**
         * Time window for reuse detection in seconds
         */
        @Min(0)
        private int reuseDetectionWindowSeconds = 10;
    }

    @Data
    public static class RsaKey {
        /**
         * Private key for signing (PEM format without headers)
         */
        @NotBlank
        private String privateKey;

        /**
         * Public key for verification (PEM format without headers)
         */
        @NotBlank
        private String publicKey;

        /**
         * Key ID for key rotation support
         */
        @NotBlank
        private String keyId = "default";

        /**
         * Key rotation interval in days
         */
        @Min(1)
        private int rotationIntervalDays = 90;
    }

    /**
     * Get access token TTL in milliseconds
     */
    public long getAccessTokenTtlMillis() {
        
        return accessToken.getTtl().toMillis();
    }

    /**
     * Get refresh token TTL in milliseconds
     */
    public long getRefreshTokenTtlMillis() {
        return refreshToken.getTtl().toMillis();
    }

    /**
     * Get access token TTL in seconds
     */
    public long getAccessTokenTtlSeconds() {
        return accessToken.getTtl().getSeconds();
    }

    /**
     * Get refresh token TTL in seconds
     */
    public long getRefreshTokenTtlSeconds() {
        return refreshToken.getTtl().getSeconds();
    }
}