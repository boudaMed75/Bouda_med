package bouda.med.company.user;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import bouda.med.company.token.Token;
import bouda.med.company.token.TokenType;

/**
 * Enterprise-grade Token repository with comprehensive security features.
 * Supports JTI tracking, device management, and token family operations.
 */
public interface TokenDao extends JpaRepository<Token, Long> {

    /**
     * Find all valid tokens for a user (not expired and not revoked)
     */
    @Query("""
        SELECT t FROM Token t 
        WHERE t.user.id = :userId 
        AND t.expired = false 
        AND t.revoked = false
        """)
    List<Token> findAllValidTokenByUser(@Param("userId") String userId);

    /**
     * Find all valid tokens for a user by token type
     */
    @Query("""
        SELECT t FROM Token t 
        WHERE t.user.id = :userId 
        AND t.tokenType = :tokenType 
        AND t.expired = false 
        AND t.revoked = false
        """)
    List<Token> findAllValidTokenByUserAndType(@Param("userId") String userId, 
                                               @Param("tokenType") TokenType tokenType);

    /**
     * Find token by JTI (JWT ID) - enterprise security feature
     */
    Optional<Token> findByJti(String jti);

    /**
     * Find token by hash (for refresh token validation)
     */
    Optional<Token> findByTokenHash(String tokenHash);

    /**
     * Find all tokens in a token family
     */
    @Query("""
        SELECT t FROM Token t 
        WHERE t.tokenFamily = :tokenFamily
        """)
    List<Token> findAllByTokenFamily(@Param("tokenFamily") String tokenFamily);

    /**
     * Find tokens by device fingerprint (for device-based security)
     */
    @Query("""
        SELECT t FROM Token t 
        WHERE t.user.id = :userId 
        AND t.deviceFingerprint = :deviceFingerprint 
        AND t.expired = false 
        AND t.revoked = false
        """)
    List<Token> findAllValidTokenByUserAndDevice(@Param("userId") String userId, 
                                                 @Param("deviceFingerprint") String deviceFingerprint);

    /**
     * Revoke all tokens in a token family (security measure)
     */
    @Modifying
    @Transactional
    @Query("""
        UPDATE Token t 
        SET t.revoked = true, t.revokedAt = :revokedAt 
        WHERE t.tokenFamily = :tokenFamily
        """)
    int revokeAllByTokenFamily(@Param("tokenFamily") String tokenFamily, 
                               @Param("revokedAt") Instant revokedAt);

    /**
     * Revoke all tokens for a user
     */
    @Modifying
    @Transactional
    @Query("""
        UPDATE Token t 
        SET t.revoked = true, t.revokedAt = :revokedAt 
        WHERE t.user.id = :userId
        """)
    int revokeAllByUser(@Param("userId") String userId, 
                        @Param("revokedAt") Instant revokedAt);

    /**
     * Revoke all tokens for a user and device
     */
    @Modifying
    @Transactional
    @Query("""
        UPDATE Token t 
        SET t.revoked = true, t.revokedAt = :revokedAt 
        WHERE t.user.id = :userId 
        AND t.deviceFingerprint = :deviceFingerprint
        """)
    int revokeAllByUserAndDevice(@Param("userId") String userId, 
                                 @Param("deviceFingerprint") String deviceFingerprint,
                                 @Param("revokedAt") Instant revokedAt);

    /**
     * Mark expired tokens as expired (cleanup job)
     */
    @Modifying
    @Transactional
    @Query("""
        UPDATE Token t 
        SET t.expired = true 
        WHERE t.expiresAt < :now 
        AND t.expired = false
        """)
    int markExpiredTokens(@Param("now") Instant now);

    /**
     * Delete old revoked tokens (cleanup job)
     */
    @Modifying
    @Transactional
    @Query("""
        DELETE FROM Token t 
        WHERE t.revoked = true 
        AND t.revokedAt < :cutoffDate
        """)
    int deleteOldRevokedTokens(@Param("cutoffDate") Instant cutoffDate);

    /**
     * Count active tokens for user and type (for rate limiting)
     */
    @Query("""
        SELECT COUNT(t) FROM Token t 
        WHERE t.user.id = :userId 
        AND t.tokenType = :tokenType 
        AND t.expired = false 
        AND t.revoked = false
        """)
    long countActiveTokensByUserAndType(@Param("userId") String userId, 
                                        @Param("tokenType") TokenType tokenType);

    /**
     * Find recently used refresh tokens for reuse detection
     */
    @Query("""
        SELECT t FROM Token t 
        WHERE t.jti = :jti 
        AND t.tokenType = :tokenType 
        AND t.lastUsedAt > :recentThreshold
        """)
    List<Token> findRecentlyUsedTokens(@Param("jti") String jti, 
                                       @Param("tokenType") TokenType tokenType,
                                       @Param("recentThreshold") Instant recentThreshold);

    // Legacy method removed - use findByTokenHash(String tokenHash) for secure hash-based lookup
    // or findByJti(String jti) for JWT ID-based lookup instead
    // Optional<Token> findByToken(String token); - REMOVED: No 'token' property exists in Token entity
}
