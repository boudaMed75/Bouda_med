package bouda.med.company.config.security;

import bouda.med.company.token.TokenType;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;

/**
 * Information about a generated JWT token
 */
@Data
@Builder
public class JwtTokenInfo {
    private String token;
    private String jti;
    private TokenType tokenType;
    private String userId;
    private Instant issuedAt;
    private Instant expiresAt;
}