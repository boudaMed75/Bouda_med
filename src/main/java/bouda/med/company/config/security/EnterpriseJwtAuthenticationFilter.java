package bouda.med.company.config.security;

import bouda.med.company.token.TokenType;
import bouda.med.company.user.TokenDao;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Enterprise JWT authentication filter with comprehensive security validation.
 * Validates access tokens and establishes security context for protected endpoints.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class EnterpriseJwtAuthenticationFilter extends OncePerRequestFilter {

    private final EnterpriseJwtService jwtService;
    private final UserDetailsService userDetailsService;
    private final TokenDao tokenRepository;

    // Endpoints that should bypass JWT validation
    private static final List<String> EXCLUDED_PATHS = List.of(
            "/api/v1/auth/login",
            "/api/v1/auth/refresh",
            "/api/v1/auth/health",
            "/actuator/health",
            "/api/v1/auth/oauth2/google/verify",
            "/actuator/info",
            "/error"
    );

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain) throws ServletException, IOException {

        try {
            // Skip JWT validation for excluded paths
            if (shouldSkipFilter(request)) {
                filterChain.doFilter(request, response);
                return;
            }

            // Extract JWT token from Authorization header
            String authHeader = request.getHeader("Authorization");
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                // log.debug("No JWT token found in request to {}", request.getRequestURI());
                filterChain.doFilter(request, response);
                return;
            }

            String jwtToken = authHeader.substring(7);


            System.out.println(jwtToken);

            // Validate JWT token
            JwtValidationResult validation = jwtService.validateToken(jwtToken);

            System.out.println(validation.toString());

            if (!validation.isValid()) {
                
                handleInvalidToken(response, validation);
                return;
            }

            // Ensure this is an access token (not refresh token)
            if (validation.getTokenType() != TokenType.ACCESS) {
                log.warn("Non-access token used for request to {}: {}", 
                        request.getRequestURI(), validation.getTokenType());
                handleInvalidToken(response, validation);
                return;
            }

            // Check if user is already authenticated
            if (SecurityContextHolder.getContext().getAuthentication() != null) {
                filterChain.doFilter(request, response);
                return;
            }

            // Load user details
            String username = validation.getSubject();
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);

            // Additional token validation with user context
            if (!jwtService.isTokenValidForUser(jwtToken, userDetails)) {
                // log.warn("Token validation failed for user {} on request to {}", 
                //         username, request.getRequestURI());
                handleInvalidToken(response, validation);
                return;
            }

            // Check token revocation (for access tokens, we might implement blacklisting)
            if (isTokenRevoked(validation.getJti())) {
                // log.warn("Revoked token used by user {} for request to {}", 
                //         username, request.getRequestURI());
                handleRevokedToken(response);
                return;
            }

            // Create authentication token
            UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                    userDetails,
                    null,
                    userDetails.getAuthorities()
            );
            authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

            // Set authentication in security context
            SecurityContextHolder.getContext().setAuthentication(authToken);

            log.debug("Successfully authenticated user {} for request to {}", 
                    username, request.getRequestURI());

        } catch (Exception e) {
            log.error("Error during JWT authentication for request to {}", 
                    request.getRequestURI(), e);
            handleAuthenticationError(response);
            return;
        }

        filterChain.doFilter(request, response);
    }

    /**
     * Check if the filter should be skipped for this request
     */
    private boolean shouldSkipFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return EXCLUDED_PATHS.stream().anyMatch(path::startsWith) ||
               request.getMethod().equals("OPTIONS"); // Allow CORS preflight
    }

    /**
     * Check if token is revoked (for access tokens we might maintain a blacklist)
     * For now, we'll skip this check as access tokens are short-lived
     */
    private boolean isTokenRevoked(String jti) {
        // TODO: Implement access token blacklist if needed
        // For short-lived access tokens, revocation is typically handled by
        // revoking refresh tokens and letting access tokens expire naturally
        return false;
    }

    /**
     * Handle invalid token response
     */
    private void handleInvalidToken(HttpServletResponse response, JwtValidationResult validation) 
            throws IOException {
        response.setContentType("application/json");
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.getOutputStream().println("""
                {
                    "error": "INVALID_TOKEN",
                    "message": "%s",
                    "timestamp": "%s"
                }
                """.formatted(
                    validation.getErrorMessage() != null ? validation.getErrorMessage() : "Invalid access token",
                    java.time.Instant.now().toString()
                ));
    }

    /**
     * Handle revoked token response
     */
    private void handleRevokedToken(HttpServletResponse response) throws IOException {
        response.setContentType("application/json");
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.getOutputStream().println("""
                {
                    "error": "TOKEN_REVOKED",
                    "message": "Access token has been revoked",
                    "timestamp": "%s"
                }
                """.formatted(java.time.Instant.now().toString()));
    }

    /**
     * Handle authentication error response
     */
    private void handleAuthenticationError(HttpServletResponse response) throws IOException {
        response.setContentType("application/json");
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.getOutputStream().println("""
                {
                    "error": "AUTHENTICATION_ERROR",
                    "message": "Authentication failed due to server error",
                    "timestamp": "%s"
                }
                """.formatted(java.time.Instant.now().toString()));
    }
}