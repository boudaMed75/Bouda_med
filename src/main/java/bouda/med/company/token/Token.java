package bouda.med.company.token;

import java.time.Instant;
import java.util.UUID;

import bouda.med.company.models.audit.AuditableEntity;
import bouda.med.company.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * Enhanced Token entity for enterprise-grade JWT security.
 * Supports access/refresh token management with hash storage, device tracking,
 * and comprehensive security features for token family management.
 */
@Entity
@Table(name = "tokens", indexes = {
    @Index(name = "idx_token_jti", columnList = "jti", unique = true),
    @Index(name = "idx_token_user_type", columnList = "user_id, token_type"),
    @Index(name = "idx_token_user_device", columnList = "user_id, device_fingerprint"),
    @Index(name = "idx_token_revoked_expired", columnList = "revoked, expired"),
    @Index(name = "idx_token_expires_at", columnList = "expires_at"),
    @Index(name = "idx_token_family", columnList = "token_family"),
    @Index(name = "idx_token_created_at", columnList = "created_at")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true, exclude = {"user", "tokenHash"})
@ToString(exclude = {"user", "tokenHash"})
public class Token extends AuditableEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * User who owns this token
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    /**
     * Type of token (ACCESS or REFRESH)
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "token_type", nullable = false)
    private TokenType tokenType;
    
    /**
     * Hash of the actual token (never store tokens in plaintext)
     * For refresh tokens: BCrypt hash of the UUID token
     * For access tokens: Hash of the JWT for revocation checking
     */
    @Column(name = "token_hash", length = 2048, nullable = false)
    private String tokenHash;
    
    /**
     * Unique identifier for this specific token (JWT ID)
     * Used for token blacklisting and tracking
     */
    @Column(name = "jti", length = 36, nullable = false, unique = true)
    private String jti;
    
    /**
     * Token family identifier for grouped revocation
     * All tokens created in the same authentication session share this ID
     */
    @Column(name = "token_family", length = 36, nullable = false)
    private String tokenFamily;
    
    /**
     * Whether this token has been explicitly revoked
     */
    @Column(name = "revoked", nullable = false)
    @Builder.Default
    private Boolean revoked = false;
    
    /**
     * Whether this token has expired (automatically set by cleanup job)
     */
    @Column(name = "expired", nullable = false)
    @Builder.Default
    private Boolean expired = false;
    
    /**
     * Timestamp when this token was created
     */
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
    
    /**
     * Timestamp when this token expires
     */
    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;
    
    /**
     * User agent string from the client that created this token
     * Used for device tracking and suspicious activity detection
     */
    @Column(name = "user_agent", length = 1000)
    private String userAgent;
    
    /**
     * IP address from which this token was created
     * Used for security monitoring and geographic restrictions
     */
    @Column(name = "ip_address", length = 45) // IPv6 max length
    private String ipAddress;
    
    /**
     * Device fingerprint for enhanced security
     * Combination of user agent, screen resolution, timezone, etc.
     */
    @Column(name = "device_fingerprint", length = 128)
    private String deviceFingerprint;
    
    /**
     * Last time this token was used (for refresh tokens)
     * Helps detect inactive tokens for cleanup
     */
    @Column(name = "last_used_at")
    private Instant lastUsedAt;
    
    /**
     * Number of times this refresh token has been used
     * Helps detect unusual usage patterns
     */
    @Column(name = "use_count")
    @Builder.Default
    private Integer useCount = 0;
    
    /**
     * Scope or permissions associated with this token
     * JSON string containing roles and permissions
     */
    @Column(name = "scopes", length = 1000)
    private String scopes;
    
    /**
     * Additional metadata for this token (JSON format)
     * Can store device info, location, etc.
     */
    @Column(name = "metadata", columnDefinition = "TEXT")
    private String metadata;
    
    /**
     * Timestamp when this token was revoked (for audit purposes)
     */
    @Column(name = "revoked_at")
    private Instant revokedAt;
    
    /**
     * Generate JTI and token family if not set
     */
    @PrePersist
    public void prePersist() {
        if (jti == null) {
            jti = UUID.randomUUID().toString();
        }
        if (tokenFamily == null) {
            tokenFamily = UUID.randomUUID().toString();
        }
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }
    
    /**
     * Check if this token is currently valid
     * @return true if token is not revoked, not expired, and not past expiration time
     */
    public boolean isValid() {
        return !Boolean.TRUE.equals(revoked) && 
               !Boolean.TRUE.equals(expired) && 
               (expiresAt == null || expiresAt.isAfter(Instant.now()));
    }
    
    /**
     * Check if this token has expired based on time
     * @return true if current time is past expiration time
     */
    public boolean isExpiredByTime() {
        return expiresAt != null && expiresAt.isBefore(Instant.now());
    }
    
    /**
     * Mark this token as revoked
     */
    public void revoke() {
        this.revoked = true;
    }
    
    /**
     * Mark this token as expired
     */
    public void expire() {
        this.expired = true;
    }
    
    /**
     * Update last used timestamp and increment use count
     */
    public void markUsed() {
        this.lastUsedAt = Instant.now();
        this.useCount = (useCount != null ? useCount : 0) + 1;
    }
    
    /**
     * Get time until expiration in seconds
     * @return seconds until expiration, or 0 if already expired
     */
    public long getSecondsUntilExpiration() {
        if (expiresAt == null) {
            return Long.MAX_VALUE;
        }
        long seconds = expiresAt.getEpochSecond() - Instant.now().getEpochSecond();
        return Math.max(0, seconds);
    }
    
    /**
     * Check if this token belongs to the same family as another token
     */
    public boolean isSameFamily(Token other) {
        return other != null && tokenFamily != null && tokenFamily.equals(other.getTokenFamily());
    }
    
    /**
     * Check if this token was created from the same device as another token
     */
    public boolean isSameDevice(Token other) {
        return other != null && deviceFingerprint != null && 
               deviceFingerprint.equals(other.getDeviceFingerprint());
    }
    
    /**
     * Check if this token is revoked
     * @return true if token has been revoked
     */
    public boolean isRevoked() {
        return Boolean.TRUE.equals(revoked);
    }
    
    /**
     * Check if this token is expired
     * @return true if token has been marked as expired
     */
    public boolean isExpired() {
        return Boolean.TRUE.equals(expired);
    }
    
    /**
     * Set the revoked timestamp
     * @param revokedAt timestamp when token was revoked
     */
    public void setRevokedAt(Instant revokedAt) {
        this.revokedAt = revokedAt;
    }
    
    /**
     * Get the revoked timestamp
     * @return timestamp when token was revoked, or null if not revoked
     */
    public Instant getRevokedAt() {
        return revokedAt;
    }
}
