package bouda.med.company.services.auth;

import bouda.med.company.config.security.*;
import bouda.med.company.services.encryption.EncryptionService;
import bouda.med.company.services.security.SecurityAuditService;
import bouda.med.company.token.Token;
import bouda.med.company.token.TokenType;
import bouda.med.company.user.TokenDao;
import bouda.med.company.user.User;
import bouda.med.company.user.UserDao;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Enterprise authentication service with refresh token rotation and comprehensive security.
 * Implements best practices for JWT security including reuse detection and token family management.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EnterpriseAuthService {

    private final AuthenticationManager authenticationManager;
    private final EnterpriseJwtService jwtService;
    private final TokenDao tokenRepository;
    private final UserDao userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtProperties jwtProperties;
    private final SecurityAuditService securityAuditService;
    private final Clock clock = Clock.systemUTC();
    private final EncryptionService encryptionService;

    /**
     * Authenticate user and generate token pair
     */
    @Transactional
    public AuthenticationResponse login(LoginRequest request, DeviceInfo deviceInfo) {
        try {
            // Authenticate user credentials


            // System.out.println(encryptionService.encrypt(request.getEmail()));
        
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );









            User user = (User) authentication.getPrincipal();

        
            // Check if user has too many active sessions
            validateActiveTokenLimits(user);

            // Generate new token pair
            TokenPair tokenPair = jwtService.generateTokenPair(user);
            
            // Create token family for this login session
            String tokenFamily = generateTokenFamily();
            
            // Persist refresh token (never store access token)
            Token refreshTokenEntity = createRefreshTokenEntity(
                tokenPair.getRefreshToken(), 
                user, 
                deviceInfo, 
                tokenFamily
            );
            tokenRepository.save(refreshTokenEntity);

            log.info("User {} logged in successfully from device {}", 
                    user.getEmail(), deviceInfo.getDeviceFingerprint());
            
            // Audit successful authentication
            securityAuditService.logSuccessfulAuthentication(
                user.getId(),
                user.getEmail(),
                deviceInfo.getIpAddress(),
                deviceInfo.getUserAgent(),
                deviceInfo.getDeviceFingerprint()
            );

            return AuthenticationResponse.builder()
                    .accessToken(tokenPair.getAccessToken().getToken())
                    .refreshToken(tokenPair.getRefreshToken().getToken())
                    .tokenType("Bearer")
                    .expiresIn(jwtProperties.getAccessTokenTtlSeconds())
                    .user(UserResponse.fromUser(user))
                    .build();

        } catch (Exception e) {
            log.warn("Authentication failed for email: {}", request.getEmail(), e);
            throw new AuthenticationException("Invalid credentials");
        }
    }

    /**
     * Refresh tokens with rotation and reuse detection
     */
    @Transactional
    public AuthenticationResponse refreshTokens(RefreshTokenRequest request, DeviceInfo deviceInfo) {
        try {
            // Validate refresh token
            JwtValidationResult validation = jwtService.validateToken(request.getRefreshToken());
            if (!validation.isValid()) {
                throw new SecurityException("Invalid refresh token: " + validation.getError());
            }

            // Find token in database
            Token existingToken = tokenRepository.findByJti(validation.getJti())
                    .orElseThrow(() -> new SecurityException("Refresh token not found"));

            // Verify token hash matches
            if (!passwordEncoder.matches(request.getRefreshToken(), existingToken.getTokenHash())) {
                log.warn("Refresh token hash mismatch for JTI: {}", validation.getJti());
                throw new SecurityException("Invalid refresh token");
            }

            // Check for reuse detection
            if (existingToken.isRevoked() || existingToken.isExpired()) {
                handleTokenReuse(existingToken, deviceInfo);
                throw new SecurityException("Refresh token reuse detected");
            }

            // Update usage tracking
            existingToken.setLastUsedAt(clock.instant());
            existingToken.setUseCount(existingToken.getUseCount() + 1);

            User user = existingToken.getUser();

            // Generate new token pair (rotation)
            TokenPair newTokenPair = jwtService.generateTokenPair(user);

            // Revoke old refresh token
            revokeToken(existingToken);

            // Create new refresh token entity
            Token newRefreshToken = createRefreshTokenEntity(
                newTokenPair.getRefreshToken(),
                user,
                deviceInfo,
                existingToken.getTokenFamily() // Keep same token family
            );
            tokenRepository.save(newRefreshToken);

            log.info("Tokens refreshed successfully for user {} from device {}", 
                    user.getEmail(), deviceInfo.getDeviceFingerprint());

            return AuthenticationResponse.builder()
                    .accessToken(newTokenPair.getAccessToken().getToken())
                    .refreshToken(newTokenPair.getRefreshToken().getToken())
                    .tokenType("Bearer")
                    .expiresIn(jwtProperties.getAccessTokenTtlSeconds())
                    .user(UserResponse.fromUser(user))
                    .build();

        } catch (Exception e) {
            log.warn("Token refresh failed", e);
            throw new SecurityException("Token refresh failed: " + e.getMessage());
        }
    }

    /**
     * Logout and revoke tokens
     */
    @Transactional
    public void logout(LogoutRequest request, DeviceInfo deviceInfo) {
        try {
            if (request.getRefreshToken() != null) {
                JwtValidationResult validation = jwtService.validateToken(request.getRefreshToken());
                if (validation.isValid()) {
                    Token token = tokenRepository.findByJti(validation.getJti()).orElse(null);
                    if (token != null) {
                        if (request.isLogoutFromAllDevices()) {
                            // Revoke all tokens for user
                            revokeAllUserTokens(token.getUser());
                        } else {
                            // Revoke only current device tokens
                            revokeDeviceTokens(token.getUser(), deviceInfo.getDeviceFingerprint());
                        }
                    }
                }
            }

            log.info("User logged out successfully from device {}", deviceInfo.getDeviceFingerprint());

        } catch (Exception e) {
            log.warn("Logout process encountered error", e);
        }
    }

    /**
     * Get all active sessions for a user
     */
    @Transactional(readOnly = true)
    public ActiveSessionsResponse getUserSessions(String userId, String currentDeviceFingerprint) {
        List<Token> activeSessions = tokenRepository.findAllValidTokenByUserAndType(
            userId, TokenType.REFRESH
        );

        List<ActiveSessionsResponse.SessionInfo> sessionInfos = activeSessions.stream()
                .map(token -> ActiveSessionsResponse.SessionInfo.builder()
                        .jti(token.getJti())
                        .deviceFingerprint(token.getDeviceFingerprint())
                        .ipAddress(token.getIpAddress())
                        .userAgent(token.getUserAgent())
                        .createdAt(token.getCreatedAt())
                        .lastUsedAt(token.getLastUsedAt())
                        .useCount(token.getUseCount() != null ? token.getUseCount() : 0)
                        .current(token.getDeviceFingerprint() != null && 
                                token.getDeviceFingerprint().equals(currentDeviceFingerprint))
                        .build())
                .sorted((s1, s2) -> {
                    // Current session first, then by last used time (most recent first)
                    if (s1.isCurrent() && !s2.isCurrent()) return -1;
                    if (!s1.isCurrent() && s2.isCurrent()) return 1;
                    return s2.getLastUsedAt().compareTo(s1.getLastUsedAt());
                })
                .collect(Collectors.toList());

        log.info("Retrieved {} active sessions for user {}", sessionInfos.size(), userId);

        return ActiveSessionsResponse.builder()
                .sessions(sessionInfos)
                .build();
    }

    /**
     * Revoke a specific session by JTI
     */
    @Transactional
    public void revokeSession(String jti, String userId) {
        Token token = tokenRepository.findByJti(jti)
                .orElseThrow(() -> new SecurityException("Session not found"));

        // Verify the token belongs to the requesting user
        if (!token.getUser().getId().equals(userId)) {
            log.warn("User {} attempted to revoke session {} belonging to user {}", 
                    userId, jti, token.getUser().getId());
            throw new SecurityException("Session not found");
        }

        // Check if token is already revoked
        if (token.isRevoked()) {
            log.warn("Attempted to revoke already revoked session: {}", jti);
            throw new SecurityException("Session already revoked");
        }

        // Revoke the token
        revokeToken(token);

        log.info("Session {} revoked by user {} for device {}", 
                jti, userId, token.getDeviceFingerprint());
    }

    /**
     * Validate active token limits for security
     */
    private void validateActiveTokenLimits(User user) {
        long activeRefreshTokens = tokenRepository.countActiveTokensByUserAndType(
            user.getId(), TokenType.REFRESH
        );

        if (activeRefreshTokens >= jwtProperties.getRefreshToken().getMaxConcurrentTokens()) {
            // Revoke oldest tokens to make room
            List<Token> userTokens = tokenRepository.findAllValidTokenByUserAndType(
                user.getId(), TokenType.REFRESH
            );
            
            userTokens.stream()
                    .sorted((t1, t2) -> t1.getCreatedAt().compareTo(t2.getCreatedAt()))
                    .limit(userTokens.size() - jwtProperties.getRefreshToken().getMaxConcurrentTokens() + 1)
                    .forEach(this::revokeToken);
        }
    }

    /**
     * Handle token reuse scenario (security incident)
     */
    private void handleTokenReuse(Token reuseToken, DeviceInfo deviceInfo) {
        log.warn("Token reuse detected! JTI: {}, User: {}, Device: {}, Original device: {}", 
                reuseToken.getJti(), 
                reuseToken.getUser().getEmail(),
                deviceInfo.getDeviceFingerprint(),
                reuseToken.getDeviceFingerprint());

        // Revoke entire token family as security measure
        if (reuseToken.getTokenFamily() != null) {
            int revokedCount = tokenRepository.revokeAllByTokenFamily(
                reuseToken.getTokenFamily(), 
                clock.instant()
            );
            log.warn("Revoked {} tokens in family {} due to reuse detection", 
                    revokedCount, reuseToken.getTokenFamily());
        }

        // TODO: Send security alert notification
        // TODO: Log security incident for monitoring
    }

    /**
     * Create refresh token entity with security metadata
     */
    private Token createRefreshTokenEntity(JwtTokenInfo refreshToken, User user, 
                                          DeviceInfo deviceInfo, String tokenFamily) {
        return Token.builder()
                .jti(refreshToken.getJti())
                .tokenHash(passwordEncoder.encode(refreshToken.getToken()))
                .tokenType(TokenType.REFRESH)
                .tokenFamily(tokenFamily)
                .user(user)
                .deviceFingerprint(deviceInfo.getDeviceFingerprint())
                .ipAddress(deviceInfo.getIpAddress())
                .userAgent(deviceInfo.getUserAgent())
                .createdAt(refreshToken.getIssuedAt())
                .expiresAt(refreshToken.getExpiresAt())
                .lastUsedAt(refreshToken.getIssuedAt())
                .useCount(0)
                .expired(false)
                .revoked(false)
                .build();
    }

    /**
     * Revoke single token
     */
    private void revokeToken(Token token) {
        token.setRevoked(true);
        token.setRevokedAt(clock.instant());
        tokenRepository.save(token);
    }

    /**
     * Revoke all tokens for user
     */
    private void revokeAllUserTokens(User user) {
        int revokedCount = tokenRepository.revokeAllByUser(user.getId(), clock.instant());
        log.info("Revoked {} tokens for user {}", revokedCount, user.getEmail());
    }

    /**
     * Revoke all tokens for user and device
     */
    private void revokeDeviceTokens(User user, String deviceFingerprint) {
        int revokedCount = tokenRepository.revokeAllByUserAndDevice(
            user.getId(), deviceFingerprint, clock.instant()
        );
        log.info("Revoked {} tokens for user {} on device {}", 
                revokedCount, user.getEmail(), deviceFingerprint);
    }

    /**
     * Generate unique token family identifier
     */
    private String generateTokenFamily() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    /**
     * Custom exceptions
     */
    public static class AuthenticationException extends RuntimeException {
        public AuthenticationException(String message) {
            super(message);
        }
    }

    public static class SecurityException extends RuntimeException {
        public SecurityException(String message) {
            super(message);
        }
    }
}