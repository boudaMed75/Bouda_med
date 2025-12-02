package bouda.med.company.controller.Auth;

import bouda.med.company.config.security.DeviceInfo;
import bouda.med.company.services.auth.*;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Enterprise authentication controller with comprehensive security features.
 * Implements secure login, refresh token rotation, logout, and session management.
 */
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Slf4j

public class EnterpriseAuthController {

    private final EnterpriseAuthService authService;

    /**
     * User login with device tracking and comprehensive security
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse) {
        
        try {
            DeviceInfo deviceInfo = extractDeviceInfo(httpRequest);
            AuthenticationResponse response = authService.login(request, deviceInfo);

            System.out.println("Refresh token generated: " + response.getRefreshToken());
            
            // Set refresh token as HttpOnly cookie for security
            setRefreshTokenCookie(httpResponse, response.getRefreshToken());
            
            // Remove refresh token from response body for security
            response.setRefreshToken(null);
            
            log.info("User {} logged in successfully from {}", 
                    request.getEmail(), deviceInfo.getIpAddress());
            
            return ResponseEntity.ok(response);
            
        } catch (EnterpriseAuthService.AuthenticationException e) {
            log.warn("Authentication failed for {}: {}", request.getEmail(), e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "AUTHENTICATION_FAILED", 
                               "message", "Invalid credentials"));
                               
        } catch (Exception e) {
            log.error("Login error for {}", request.getEmail(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "LOGIN_ERROR", 
                               "message", "Login failed due to server error"));
        }
    }

    /**
     * Refresh tokens with rotation and reuse detection
     */
    @PostMapping("/refresh")
    public ResponseEntity<?> refreshTokens(
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse,
            @RequestBody(required = false) RefreshTokenRequest request) {
        
        try {
            // Get refresh token from cookie or request body
            String refreshToken = getRefreshToken(httpRequest, request);
            System.out.println("Refresh token received: " + refreshToken);
            
            if (refreshToken == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "MISSING_REFRESH_TOKEN", 
                                   "message", "Refresh token is required"));
            }
            
            DeviceInfo deviceInfo = extractDeviceInfo(httpRequest);
            RefreshTokenRequest refreshRequest = RefreshTokenRequest.builder()
                    .refreshToken(refreshToken)
                    .build();
                    
            AuthenticationResponse response = authService.refreshTokens(refreshRequest, deviceInfo);
            
            // Set new refresh token as HttpOnly cookie
            setRefreshTokenCookie(httpResponse, response.getRefreshToken());
            
            // Remove refresh token from response body
            response.setRefreshToken(null);
            
            log.info("Tokens refreshed successfully for user {} from {}", 
                    response.getUser().getEmail(), deviceInfo.getIpAddress());
            
            return ResponseEntity.ok(response);
            
        } catch (EnterpriseAuthService.SecurityException e) {
            log.warn("Token refresh failed: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "REFRESH_FAILED", 
                               "message", e.getMessage()));
                               
        } catch (Exception e) {
            log.error("Token refresh error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "REFRESH_ERROR", 
                               "message", "Token refresh failed due to server error"));
        }
    }

    /**
     * Logout from current device or all devices
     */
    @PostMapping("/logout")
    public ResponseEntity<?> logout(
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse,
            @RequestBody(required = false) LogoutRequest request) {
        
        try {
            String refreshToken = getRefreshToken(httpRequest, 
                    RefreshTokenRequest.builder().refreshToken(
                        request != null ? request.getRefreshToken() : null
                    ).build());
                    
            DeviceInfo deviceInfo = extractDeviceInfo(httpRequest);
            LogoutRequest logoutRequest = LogoutRequest.builder()
                    .refreshToken(refreshToken)
                    .logoutFromAllDevices(request != null ? request.isLogoutFromAllDevices() : false)
                    .build();
                    
            authService.logout(logoutRequest, deviceInfo);
            
            // Clear refresh token cookie
            clearRefreshTokenCookie(httpResponse);
            
            log.info("User logged out successfully from {}", deviceInfo.getIpAddress());
            
            return ResponseEntity.ok(Map.of("message", "Logout successful"));
            
        } catch (Exception e) {
            log.error("Logout error", e);
            return ResponseEntity.ok(Map.of("message", "Logout completed")); // Always return success for logout
        }
    }

    /**
     * Get current user sessions (protected endpoint)
     */
    @GetMapping("/sessions")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> getUserSessions(
            Authentication authentication,
            HttpServletRequest httpRequest) {
        try {
            // Get authenticated user details
            String userId = authentication.getName();
            DeviceInfo deviceInfo = extractDeviceInfo(httpRequest);
            
            // Get active sessions from service
            ActiveSessionsResponse sessions = authService.getUserSessions(
                userId, deviceInfo.getDeviceFingerprint()
            );
            
            log.info("Retrieved {} sessions for user {}", 
                    sessions.getSessions().size(), userId);
            
            return ResponseEntity.ok(sessions);
            
        } catch (Exception e) {
            log.error("Error fetching user sessions", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "SESSIONS_ERROR", 
                               "message", "Failed to fetch sessions"));
        }
    }

    /**
     * Revoke specific session (protected endpoint)
     */
    @DeleteMapping("/sessions/{sessionId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> revokeSession(
            @PathVariable String sessionId,
            Authentication authentication) {
        try {
            // Get authenticated user details
            String userId = authentication.getName();
            
            // Revoke the session
            authService.revokeSession(sessionId, userId);
            
            log.info("Session {} revoked successfully by user {}", sessionId, userId);
            
            return ResponseEntity.ok(Map.of(
                    "message", "Session revoked successfully",
                    "sessionId", sessionId
            ));
            
        } catch (EnterpriseAuthService.SecurityException e) {
            log.warn("Failed to revoke session {}: {}", sessionId, e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "SESSION_NOT_FOUND", 
                               "message", e.getMessage()));
                               
        } catch (Exception e) {
            log.error("Error revoking session {}", sessionId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "REVOKE_ERROR", 
                               "message", "Failed to revoke session"));
        }
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<?> health() {
        return ResponseEntity.ok(Map.of(
                "status", "healthy",
                "timestamp", java.time.Instant.now(),
                "service", "enterprise-auth"
        ));
    }

    // PRIVATE HELPER METHODS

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
                "X-Forwarded-For",
                "X-Real-IP",
                "Proxy-Client-IP",
                "WL-Proxy-Client-IP",
                "HTTP_X_FORWARDED_FOR",
                "HTTP_X_FORWARDED",
                "HTTP_X_CLUSTER_CLIENT_IP",
                "HTTP_CLIENT_IP",
                "HTTP_FORWARDED_FOR",
                "HTTP_FORWARDED",
                "HTTP_VIA",
                "REMOTE_ADDR"
        };

        for (String header : headerNames) {
            String ip = request.getHeader(header);
            if (ip != null && !ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
                // Handle multiple IPs in X-Forwarded-For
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
        // Log des cookies pour le débogage
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            System.out.println("Cookies received:");
            for (Cookie cookie : cookies) {
                System.out.println(" - " + cookie.getName() + ": " + cookie.getValue());
                if ("refreshToken".equals(cookie.getName())) {
                    System.out.println("Refresh token found in cookie: " + cookie.getValue());
                    return cookie.getValue();
                }
            }
        } else {
            System.out.println("No cookies received");
        }
        
        // Fallback to request body
        String bodyToken = requestBody != null ? requestBody.getRefreshToken() : null;
        if (bodyToken != null) {
            System.out.println("Refresh token found in request body: " + bodyToken);
        }
        
        return bodyToken;
    }

    /**
     * Set refresh token as HttpOnly secure cookie - CORRIGÉ
     */
    private void setRefreshTokenCookie(HttpServletResponse response, String refreshToken) {
        Cookie cookie = new Cookie("refreshToken", refreshToken);
        cookie.setHttpOnly(true);
        cookie.setSecure(false); // false en développement (localhost), true en production
        cookie.setPath("/"); // Path racine pour être accessible partout
        cookie.setMaxAge(7 * 24 * 60 * 60); // 7 jours
        
        // Configuration SameSite pour les requêtes cross-origin
        String cookieHeader = String.format("%s=%s; Path=%s; HttpOnly; Max-Age=%d; SameSite=None%s",
                cookie.getName(),
                cookie.getValue(),
                cookie.getPath(),
                cookie.getMaxAge(),
                cookie.getSecure() ? "; Secure" : "");
        
        response.addHeader("Set-Cookie", cookieHeader);
        
        System.out.println("Cookie set: " + cookieHeader);
    }

    /**
     * Clear refresh token cookie - CORRIGÉ
     */
    private void clearRefreshTokenCookie(HttpServletResponse response) {
        Cookie cookie = new Cookie("refreshToken", "");
        cookie.setHttpOnly(true);
        cookie.setSecure(false);
        cookie.setPath("/");
        cookie.setMaxAge(0);
        
        String cookieHeader = String.format("%s=%s; Path=%s; HttpOnly; Max-Age=%d; SameSite=None%s",
                cookie.getName(),
                cookie.getValue(),
                cookie.getPath(),
                cookie.getMaxAge(),
                cookie.getSecure() ? "; Secure" : "");
        
        response.addHeader("Set-Cookie", cookieHeader);
    }
}