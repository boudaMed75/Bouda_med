package bouda.med.company.config.security;

import bouda.med.company.token.TokenType;
import io.jsonwebtoken.Claims;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.List;

/**
 * Result of JWT token validation
 */
@Data
@Builder
public class JwtValidationResult {
    private boolean valid;
    private String error;
    private String errorMessage;
    private Claims claims;
    private String jti;
    private String subject;
    private String userId;
    private TokenType tokenType;
    private List<String> roles;
    private Instant issuedAt;
    private Instant expiresAt;
}