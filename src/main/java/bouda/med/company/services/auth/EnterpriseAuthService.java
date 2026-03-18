package bouda.med.company.services.auth;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import bouda.med.company.config.security.*;
import bouda.med.company.models.Projet;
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

import bouda.med.company.services.oauth.GoogleOAuth2Service;
import com.google.api.client.http.GenericUrl;
import com.google.api.client.http.HttpRequest;
import com.google.api.client.http.HttpResponse;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.JsonObjectParser;
import com.google.api.client.json.gson.GsonFactory;
import bouda.med.company.controller.Auth.GoogleAuthController.GoogleUserInfo;

import java.time.Clock;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Enterprise authentication service with refresh token rotation and
 * comprehensive security.
 * Implements best practices for JWT security including reuse detection and
 * token family management.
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
    private final GoogleOAuth2Service googleOAuth2Service;

    /**
     * Authenticate user and generate token pair
     */
    @Transactional
    public AuthenticationResponse login(LoginRequest request, DeviceInfo deviceInfo) {
        try {
            // Authenticate user credentials

            // System.out.println(encryptionService.encrypt(request.getEmail()));

            System.out.println(request.getEmail());
            System.out.println(request.getPassword());

            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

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
                    tokenFamily);
            tokenRepository.save(refreshTokenEntity);

            log.info("User {} logged in successfully from device {}",
                    user.getEmail(), deviceInfo.getDeviceFingerprint());

            // Audit successful authentication
            securityAuditService.logSuccessfulAuthentication(
                    user.getId(),
                    user.getEmail(),
                    deviceInfo.getIpAddress(),
                    deviceInfo.getUserAgent(),
                    deviceInfo.getDeviceFingerprint());

            // Vérifier si l'utilisateur est chef de projet actif
            boolean isChefDeProjet = false;
            List<ChefDeProjetInfo> projetsInfo = Collections.emptyList();

            List<Projet> projets = user.getProjets();
            log.info("=== CHEF DE PROJET CHECK pour {} ===", user.getEmail());
            log.info("Nombre total de projets (chef): {}", projets != null ? projets.size() : 0);

            if (projets != null && !projets.isEmpty()) {
                Date now = new Date();
                log.info("Date actuelle: {}", now);

                for (Projet p : projets) {
                    log.info("  Projet: id={}, nom={}, start_date={}, end_date={}, isActive={}",
                            p.getProjectID(), p.getName(), p.getStart_date(), p.getEnd_date(), p.isActive());
                }

                List<Projet> projetsActifs = projets.stream()
                        .filter(p -> p.getStart_date() != null && p.getEnd_date() != null
                                && !now.before(p.getStart_date()) && !now.after(p.getEnd_date()))
                        .collect(Collectors.toList());

                log.info("Projets actifs (par date): {}", projetsActifs.size());

                if (!projetsActifs.isEmpty()) {
                    isChefDeProjet = true;
                    projetsInfo = projetsActifs.stream()
                            .map(p -> ChefDeProjetInfo.builder()
                                    .projectId(p.getProjectID())
                                    .projectName(p.getName())
                                    .dateFin(p.getEnd_date())
                                    .build())
                            .collect(Collectors.toList());
                    for (ChefDeProjetInfo info : projetsInfo) {
                        log.info("  -> Projet actif: id={}, nom={}, dateFin={}", info.getProjectId(),
                                info.getProjectName(), info.getDateFin());
                    }
                }
            } else {
                log.info("Aucun projet trouvé pour cet utilisateur (pas chef de projet)");
            }
            log.info("=== Résultat: chefDeProjet={} ===", isChefDeProjet);

            return AuthenticationResponse.builder()
                    .accessToken(tokenPair.getAccessToken().getToken())
                    .refreshToken(tokenPair.getRefreshToken().getToken())
                    .tokenType("Bearer")
                    .expiresIn(jwtProperties.getAccessTokenTtlSeconds())
                    .user(UserResponse.fromUser(user))
                    .chefDeProjet(isChefDeProjet)
                    .projetsInfo(projetsInfo)
                    .admin(user.getRole() != null && user.getRole().name().equals("ADMIN"))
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

            // Vérifier si l'utilisateur est chef de projet actif
            boolean isChefDeProjet = false;
            List<ChefDeProjetInfo> projetsInfo = Collections.emptyList();

            List<Projet> projets = user.getProjets();
            if (projets != null && !projets.isEmpty()) {
                Date now = new Date();
                List<Projet> projetsActifs = projets.stream()
                        .filter(p -> p.getStart_date() != null && p.getEnd_date() != null
                                && !now.before(p.getStart_date()) && !now.after(p.getEnd_date()))
                        .collect(Collectors.toList());

                if (!projetsActifs.isEmpty()) {
                    isChefDeProjet = true;
                    projetsInfo = projetsActifs.stream()
                            .map(p -> ChefDeProjetInfo.builder()
                                    .projectId(p.getProjectID())
                                    .projectName(p.getName())
                                    .dateFin(p.getEnd_date())
                                    .build())
                            .collect(Collectors.toList());
                }
            }

            return AuthenticationResponse.builder()
                    .accessToken(newTokenPair.getAccessToken().getToken())
                    .refreshToken(newTokenPair.getRefreshToken().getToken())
                    .tokenType("Bearer")
                    .expiresIn(jwtProperties.getAccessTokenTtlSeconds())
                    .user(UserResponse.fromUser(user))
                    .chefDeProjet(isChefDeProjet)
                    .projetsInfo(projetsInfo)
                    .admin(user.getRole() != null && user.getRole().name().equals("ADMIN"))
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
                userId, TokenType.REFRESH);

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
                    if (s1.isCurrent() && !s2.isCurrent())
                        return -1;
                    if (!s1.isCurrent() && s2.isCurrent())
                        return 1;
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
                user.getId(), TokenType.REFRESH);

        if (activeRefreshTokens >= jwtProperties.getRefreshToken().getMaxConcurrentTokens()) {
            // Revoke oldest tokens to make room
            List<Token> userTokens = tokenRepository.findAllValidTokenByUserAndType(
                    user.getId(), TokenType.REFRESH);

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
                    clock.instant());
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
                user.getId(), deviceFingerprint, clock.instant());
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
    // ==========================================
    // HTTP Wrapper Methods (Moved from Controller)
    // ==========================================

    /**
     * Handle user login directly from HTTP request/response
     */
    @Transactional
    public AuthenticationResponse handleLogin(LoginRequest request, HttpServletRequest httpRequest, HttpServletResponse httpResponse) {
        DeviceInfo deviceInfo = extractDeviceInfo(httpRequest);
        AuthenticationResponse response = login(request, deviceInfo);

        setRefreshTokenCookie(httpResponse, response.getRefreshToken());
        response.setRefreshToken(null);

        return response;
    }

    /**
     * Handle user login via Google OAuth2 token directly from HTTP request/response
     */
    @Transactional
    public AuthenticationResponse handleGoogleLogin(String googleAccessToken, HttpServletRequest httpRequest, HttpServletResponse httpResponse) {
        try {
            // Validate Google access token and fetch user info
            String userInfoUrl = "https://www.googleapis.com/oauth2/v3/userinfo";
            NetHttpTransport transport = new NetHttpTransport();
            GsonFactory gsonFactory = GsonFactory.getDefaultInstance();

            GenericUrl url = new GenericUrl(userInfoUrl);
            HttpRequest request = transport.createRequestFactory().buildGetRequest(url);
            request.getHeaders().setAuthorization("Bearer " + googleAccessToken);
            request.setParser(new JsonObjectParser(gsonFactory));

            HttpResponse response = request.execute();
            GoogleUserInfo userInfo = response.parseAs(GoogleUserInfo.class);

            if (userInfo.getSub() == null || userInfo.getEmail() == null) {
                throw new AuthenticationException("Invalid user information from Google");
            }

            // Convert GoogleUserInfo to map for processing
            java.util.Map<String, Object> googleUserInfoMap = new java.util.HashMap<>();
            googleUserInfoMap.put("sub", userInfo.getSub());
            googleUserInfoMap.put("email", userInfo.getEmail());
            googleUserInfoMap.put("given_name", userInfo.getGivenName());
            googleUserInfoMap.put("family_name", userInfo.getFamilyName());
            googleUserInfoMap.put("picture", userInfo.getPicture());
            googleUserInfoMap.put("email_verified", userInfo.getEmailVerified());
            googleUserInfoMap.put("name", userInfo.getName());

            // Process Google User to ensure they exist in DB
            User user = googleOAuth2Service.processGoogleUserOnly(googleUserInfoMap);

            // Now perform standard Enterprise Auth token generation
            DeviceInfo deviceInfo = extractDeviceInfo(httpRequest);
            
            // Check if user has too many active sessions
            validateActiveTokenLimits(user);

            // Generate new token pair
            TokenPair tokenPair = jwtService.generateTokenPair(user);

            // Create token family
            String tokenFamily = generateTokenFamily();

            // Persist refresh token
            Token refreshTokenEntity = createRefreshTokenEntity(
                    tokenPair.getRefreshToken(),
                    user,
                    deviceInfo,
                    tokenFamily);
            tokenRepository.save(refreshTokenEntity);

            log.info("User {} logged in via Google successfully from device {}",
                    user.getEmail(), deviceInfo.getDeviceFingerprint());

            securityAuditService.logSuccessfulAuthentication(
                    user.getId(),
                    user.getEmail(),
                    deviceInfo.getIpAddress(),
                    deviceInfo.getUserAgent(),
                    deviceInfo.getDeviceFingerprint());

            // Set refresh token cookie securely
            setRefreshTokenCookie(httpResponse, tokenPair.getRefreshToken().getToken());

            // Chef de projet check
            boolean isChefDeProjet = false;
            java.util.List<ChefDeProjetInfo> projetsInfo = java.util.Collections.emptyList();

            java.util.List<Projet> projets = user.getProjets();
            if (projets != null && !projets.isEmpty()) {
                java.util.Date now = new java.util.Date();
                java.util.List<Projet> projetsActifs = projets.stream()
                        .filter(p -> p.getStart_date() != null && p.getEnd_date() != null
                                && !now.before(p.getStart_date()) && !now.after(p.getEnd_date()))
                        .collect(java.util.stream.Collectors.toList());

                if (!projetsActifs.isEmpty()) {
                    isChefDeProjet = true;
                    projetsInfo = projetsActifs.stream()
                            .map(p -> ChefDeProjetInfo.builder()
                                    .projectId(p.getProjectID())
                                    .projectName(p.getName())
                                    .dateFin(p.getEnd_date())
                                    .build())
                            .collect(java.util.stream.Collectors.toList());
                }
            }

            return AuthenticationResponse.builder()
                    .accessToken(tokenPair.getAccessToken().getToken())
                    // refresh token is explicitly hidden from body
                    .tokenType("Bearer")
                    .expiresIn(jwtProperties.getAccessTokenTtlSeconds())
                    .user(UserResponse.fromUser(user))
                    .chefDeProjet(isChefDeProjet)
                    .projetsInfo(projetsInfo)
                    .admin(user.getRole() != null && user.getRole().name().equals("ADMIN"))
                    .build();

        } catch (java.io.IOException e) {
            log.error("Error communicating with Google: ", e);
            throw new AuthenticationException("Failed to verify Google access token");
        } catch (Exception e) {
            log.error("Google authentication failed", e);
            throw new AuthenticationException("Google authentication failed");
        }
    }

    /**
     * Handle refresh tokens directly from HTTP request/response
     */
    @Transactional
    public AuthenticationResponse handleRefreshTokens(RefreshTokenRequest request, HttpServletRequest httpRequest, HttpServletResponse httpResponse) {
        String refreshToken = getRefreshToken(httpRequest, request);
        if (refreshToken == null) {
            throw new SecurityException("Refresh token is required");
        }

        DeviceInfo deviceInfo = extractDeviceInfo(httpRequest);
        RefreshTokenRequest refreshRequest = RefreshTokenRequest.builder()
                .refreshToken(refreshToken)
                .build();

        AuthenticationResponse response = refreshTokens(refreshRequest, deviceInfo);

        setRefreshTokenCookie(httpResponse, response.getRefreshToken());
        response.setRefreshToken(null);

        return response;
    }

    /**
     * Handle logout directly from HTTP request/response
     */
    @Transactional
    public void handleLogout(LogoutRequest request, HttpServletRequest httpRequest, HttpServletResponse httpResponse) {
        String refreshToken = getRefreshToken(httpRequest,
                RefreshTokenRequest.builder().refreshToken(
                        request != null ? request.getRefreshToken() : null).build());

        DeviceInfo deviceInfo = extractDeviceInfo(httpRequest);
        LogoutRequest logoutRequest = LogoutRequest.builder()
                .refreshToken(refreshToken)
                .logoutFromAllDevices(request != null ? request.isLogoutFromAllDevices() : false)
                .build();

        logout(logoutRequest, deviceInfo);
        clearRefreshTokenCookie(httpResponse);
    }

    /**
     * Handle getting user sessions directly from HTTP request
     */
    @Transactional(readOnly = true)
    public ActiveSessionsResponse handleGetUserSessions(String userId, HttpServletRequest httpRequest) {
        DeviceInfo deviceInfo = extractDeviceInfo(httpRequest);
        return getUserSessions(userId, deviceInfo.getDeviceFingerprint());
    }

    /**
     * Extract device information from HTTP request
     */
    private DeviceInfo extractDeviceInfo(HttpServletRequest request) {
        String userAgent = request.getHeader("User-Agent");
        String ipAddress = getClientIpAddress(request);
        String deviceFingerprint = DeviceInfo.generateFingerprint(userAgent, ipAddress);

        return DeviceInfo.builder()
                .userAgent(userAgent)
                .ipAddress(ipAddress)
                .deviceFingerprint(deviceFingerprint)
                .build();
    }

    /**
     * Get client IP address considering proxies
     */
    private String getClientIpAddress(HttpServletRequest request) {
        String[] headerNames = {
                "X-Forwarded-For", "X-Real-IP", "Proxy-Client-IP", "WL-Proxy-Client-IP",
                "HTTP_X_FORWARDED_FOR", "HTTP_X_FORWARDED", "HTTP_X_CLUSTER_CLIENT_IP",
                "HTTP_CLIENT_IP", "HTTP_FORWARDED_FOR", "HTTP_FORWARDED", "HTTP_VIA", "REMOTE_ADDR"
        };

        for (String header : headerNames) {
            String ip = request.getHeader(header);
            if (ip != null && !ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
                if (ip.contains(",")) {
                    ip = ip.split(",")[0].trim();
                }
                return ip;
            }
        }
        return request.getRemoteAddr();
    }

    /**
     * Get refresh token from cookie or request body
     */
    private String getRefreshToken(HttpServletRequest request, RefreshTokenRequest requestBody) {
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if ("refreshToken".equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }
        return requestBody != null ? requestBody.getRefreshToken() : null;
    }

    /**
     * Set refresh token as HttpOnly secure cookie
     */
    private void setRefreshTokenCookie(HttpServletResponse response, String refreshToken) {
        Cookie cookie = new Cookie("refreshToken", refreshToken);
        cookie.setHttpOnly(true);
        cookie.setSecure(false); // false in dev
        cookie.setPath("/");
        cookie.setMaxAge(7 * 24 * 60 * 60);

        String cookieHeader = String.format("%s=%s; Path=%s; HttpOnly; Max-Age=%d; SameSite=None%s",
                cookie.getName(), cookie.getValue(), cookie.getPath(), cookie.getMaxAge(),
                cookie.getSecure() ? "; Secure" : "");

        response.addHeader("Set-Cookie", cookieHeader);
    }

    /**
     * Clear refresh token cookie
     */
    private void clearRefreshTokenCookie(HttpServletResponse response) {
        Cookie cookie = new Cookie("refreshToken", "");
        cookie.setHttpOnly(true);
        cookie.setSecure(false);
        cookie.setPath("/");
        cookie.setMaxAge(0);

        String cookieHeader = String.format("%s=%s; Path=%s; HttpOnly; Max-Age=%d; SameSite=None%s",
                cookie.getName(), cookie.getValue(), cookie.getPath(), cookie.getMaxAge(),
                cookie.getSecure() ? "; Secure" : "");

        response.addHeader("Set-Cookie", cookieHeader);
    }
}