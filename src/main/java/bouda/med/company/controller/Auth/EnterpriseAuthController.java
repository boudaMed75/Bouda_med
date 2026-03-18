package bouda.med.company.controller.Auth;

import bouda.med.company.services.auth.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import com.fasterxml.jackson.annotation.JsonProperty;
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
 * Implements secure login, refresh token rotation, logout, and session
 * management.
 */
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Authentication", description = "Endpoints for enterprise authentication and session management")
public class EnterpriseAuthController {

    private final EnterpriseAuthService authService;

    /**
     * User login with device tracking and comprehensive security
     */
    @PostMapping("/login")
    @Operation(summary = "Login user", description = "Authenticates a user and returns an access token along with a secure refresh token cookie.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successful login"),
            @ApiResponse(responseCode = "401", description = "Authentication failed"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<?> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse) {

        try {
            log.info("User {} is logging in", request.getEmail());
            AuthenticationResponse response = authService.handleLogin(request, httpRequest, httpResponse);
            
            log.info("User {} logged in successfully", request.getEmail());
            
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
     * Authenticate user using Google access token under the Enterprise format
     */
    @PostMapping("/google")
    @Operation(summary = "Login user with Google", description = "Authenticates a user using a Google access token and returns an enterprise access token along with a secure refresh token cookie.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successful Google login"),
            @ApiResponse(responseCode = "400", description = "Missing access token"),
            @ApiResponse(responseCode = "401", description = "Google authentication failed"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<?> authenticateWithGoogle(
            @RequestBody GoogleAccessTokenRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse) {
            
        try {
            log.info("Authenticating with Google access token...");
            
            if (request.getAccessToken() == null || request.getAccessToken().isEmpty()) {
                log.warn("No Google access token provided");
                return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "Google access token is required"
                ));
            }
            
            AuthenticationResponse response = authService.handleGoogleLogin(request.getAccessToken(), httpRequest, httpResponse);
            
            log.info("Google authentication successful");
            return ResponseEntity.ok(response);
            
        } catch (EnterpriseAuthService.AuthenticationException e) {
            log.warn("Google authentication failed: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "AUTHENTICATION_FAILED",
                            "message", e.getMessage()));
                            
        } catch (Exception e) {
            log.error("Google Login error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "LOGIN_ERROR",
                            "message", "Login failed due to server error"));
        }
    }

    /**
     * Refresh tokens with rotation and reuse detection
     */
    @PostMapping("/refresh")
    @Operation(summary = "Refresh tokens", description = "Uses a refresh token (from cookie or body) to generate a new access/refresh token pair.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tokens successfully refreshed"),
            @ApiResponse(responseCode = "401", description = "Refresh token missing, invalid, or expired"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<?> refreshTokens(
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse,
            @RequestBody(required = false) RefreshTokenRequest request) {

        try {
            AuthenticationResponse response = authService.handleRefreshTokens(request, httpRequest, httpResponse);
            log.info("Tokens refreshed successfully");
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
    @Operation(summary = "Logout user", description = "Logs out the user from the current device or all devices and clears cookies.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Logout successful")
    })
    public ResponseEntity<?> logout(
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse,
            @RequestBody(required = false) LogoutRequest request) {

        try {
            authService.handleLogout(request, httpRequest, httpResponse);
            log.info("User logged out successfully");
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
    @Operation(summary = "Get user sessions", description = "Retrieves all active sessions for the currently authenticated user.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Sessions retrieved successfully"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<?> getUserSessions(
            @Parameter(hidden = true) Authentication authentication,
            HttpServletRequest httpRequest) {
        try {
            String userId = authentication.getName();
            ActiveSessionsResponse sessions = authService.handleGetUserSessions(userId, httpRequest);

            log.info("Retrieved {} sessions for user {}", sessions.getSessions().size(), userId);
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
    @Operation(summary = "Revoke user session", description = "Revokes a specific session belonging to the currently authenticated user.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Session revoked successfully"),
            @ApiResponse(responseCode = "404", description = "Session not found or already revoked"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<?> revokeSession(
            @Parameter(description = "ID of the session to revoke", required = true) @PathVariable String sessionId,
            @Parameter(hidden = true) Authentication authentication) {
        try {
            String userId = authentication.getName();
            authService.revokeSession(sessionId, userId);

            log.info("Session {} revoked successfully by user {}", sessionId, userId);
            return ResponseEntity.ok(Map.of(
                    "message", "Session revoked successfully",
                    "sessionId", sessionId));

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
    @Operation(summary = "Health check", description = "Returns the status of the authentication service.")
    @ApiResponse(responseCode = "200", description = "Service is healthy")
    public ResponseEntity<?> health() {
        return ResponseEntity.ok(Map.of(
                "status", "healthy",
                "timestamp", java.time.Instant.now(),
                "service", "enterprise-auth"));
    }

    /**
     * Request DTO for Google access token
     */
    public static class GoogleAccessTokenRequest {
        @JsonProperty("access_token")
        private String accessToken;

        public GoogleAccessTokenRequest() {}
        
        public GoogleAccessTokenRequest(String accessToken) {
            this.accessToken = accessToken;
        }
        
        public String getAccessToken() {
            return accessToken;
        }
        
        public void setAccessToken(String accessToken) {
            this.accessToken = accessToken;
        }
    }
}