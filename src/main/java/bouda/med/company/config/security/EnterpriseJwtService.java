package bouda.med.company.config.security;

import bouda.med.company.token.TokenType;
import bouda.med.company.user.User;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.SignatureException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.security.PublicKey;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Enterprise-grade JWT service with RS256 encryption and comprehensive security features.
 * Supports access/refresh token management, key rotation, and security monitoring.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EnterpriseJwtService {

    private final JwtProperties jwtProperties;
    private final RsaKeyManager rsaKeyManager;
    private final Clock clock = Clock.systemUTC();

    /**
     * Generate access token for user authentication
     */
   public JwtTokenInfo generateAccessToken(User user) {
    String jti = generateJti();
    Instant now = clock.instant();
    // CORRECTION: Utiliser plusSeconds() au lieu de plusMillis()
    Instant expiration = now.plusSeconds(Duration.ofHours(24).getSeconds());

    Map<String, Object> claims = buildBaseClaims(user, TokenType.ACCESS);
    
    String token = Jwts.builder()
            .setHeaderParam("kid", rsaKeyManager.getCurrentKeyId())
            .setHeaderParam("typ", "JWT")
            .setClaims(claims)
            .setId(jti)
            .setSubject(user.getEmail())
            .setIssuer(jwtProperties.getIssuer())
            .setAudience(jwtProperties.getAudience())
            .setIssuedAt(Date.from(now))
            .setExpiration(Date.from(expiration))
            .signWith(rsaKeyManager.getCurrentPrivateKey(), SignatureAlgorithm.RS256)
            .compact();

    return JwtTokenInfo.builder()
            .token(token)
            .jti(jti)
            .tokenType(TokenType.ACCESS)
            .issuedAt(now)
            .expiresAt(expiration)
            .userId(user.getId())
            .build();
}
    /**
     * Generate refresh token for token rotation
     */
    public JwtTokenInfo generateRefreshToken(User user) {
        String jti = generateJti();
        Instant now = clock.instant();
        Instant expiration = now.plusMillis(jwtProperties.getRefreshTokenTtlMillis());

        Map<String, Object> claims = buildBaseClaims(user, TokenType.REFRESH);
        
        String token = Jwts.builder()
                .setHeaderParam("kid", rsaKeyManager.getCurrentKeyId())
                .setHeaderParam("typ", "JWT")
                .setClaims(claims)
                .setId(jti)
                .setSubject(user.getEmail())
                .setIssuer(jwtProperties.getIssuer())
                .setAudience(jwtProperties.getAudience())
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(expiration))
                .signWith(rsaKeyManager.getCurrentPrivateKey(), SignatureAlgorithm.RS256)
                .compact();

        return JwtTokenInfo.builder()
                .token(token)
                .jti(jti)
                .tokenType(TokenType.REFRESH)
                .issuedAt(now)
                .expiresAt(expiration)
                .userId(user.getId())
                .build();
    }

    /**
     * Generate token pair (access + refresh)
     */
    public TokenPair generateTokenPair(User user) {
        JwtTokenInfo accessToken = generateAccessToken(user);
        JwtTokenInfo refreshToken = generateRefreshToken(user);
        
        return TokenPair.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }

    /**
     * Validate and parse JWT token
     */
    public JwtValidationResult validateToken(String token) {
        try {
            Claims claims = parseToken(token);
            
            return JwtValidationResult.builder()
                    .valid(true)
                    .claims(claims)
                    .jti(claims.getId())
                    .subject(claims.getSubject())
                    .tokenType(extractTokenType(claims))
                    .userId(extractUserId(claims))
                    .roles(extractRoles(claims))
                    .issuedAt(claims.getIssuedAt().toInstant())
                    .expiresAt(claims.getExpiration().toInstant())
                    .build();
                    
        } catch (ExpiredJwtException e) {
            log.debug("JWT token expired: {}", e.getMessage());
            return JwtValidationResult.builder()
                    .valid(false)
                    .error("TOKEN_EXPIRED")
                    .errorMessage("Token has expired")
                    .build();
                    
        } catch (SignatureException e) {
            log.warn("JWT signature validation failed: {}", e.getMessage());
            return JwtValidationResult.builder()
                    .valid(false)
                    .error("INVALID_SIGNATURE")
                    .errorMessage("Token signature is invalid")
                    .build();
                    
        } catch (MalformedJwtException e) {
            log.warn("Malformed JWT token: {}", e.getMessage());
            return JwtValidationResult.builder()
                    .valid(false)
                    .error("MALFORMED_TOKEN")
                    .errorMessage("Token format is invalid")
                    .build();
                    
        } catch (UnsupportedJwtException e) {
            log.warn("Unsupported JWT token: {}", e.getMessage());
            return JwtValidationResult.builder()
                    .valid(false)
                    .error("UNSUPPORTED_TOKEN")
                    .errorMessage("Token format is not supported")
                    .build();
                    
        } catch (Exception e) {
            log.error("Unexpected error validating JWT token", e);
            return JwtValidationResult.builder()
                    .valid(false)
                    .error("VALIDATION_ERROR")
                    .errorMessage("Token validation failed")
                    .build();
        }
    }

    /**
     * Validate token for specific user
     */
    public boolean isTokenValidForUser(String token, UserDetails userDetails) {
        JwtValidationResult result = validateToken(token);
        return result.isValid() && 
               userDetails.getUsername().equals(result.getSubject());
    }

    /**
     * Extract username from token
     */
    public String extractUsername(String token) {
        JwtValidationResult result = validateToken(token);
        return result.isValid() ? result.getSubject() : null;
    }

    /**
     * Extract JTI from token
     */
    public String extractJti(String token) {
        JwtValidationResult result = validateToken(token);
        return result.isValid() ? result.getJti() : null;
    }

    /**
     * Extract user ID from token
     */
    public String extractUserId(String token) {
        JwtValidationResult result = validateToken(token);
        return result.isValid() ? result.getUserId() : null;
    }

    /**
     * Extract roles from token
     */
    public List<String> extractRoles(String token) {
        JwtValidationResult result = validateToken(token);
        return result.isValid() ? result.getRoles() : Collections.emptyList();
    }

    /**
     * Check if token is expired (including clock skew)
     */
    public boolean isTokenExpired(String token) {
        try {
            Claims claims = parseToken(token);
            Instant expiration = claims.getExpiration().toInstant();
            Instant now = clock.instant();
            
            // Allow for clock skew
            return now.isAfter(expiration.plusSeconds(jwtProperties.getClockSkewSeconds()));
        } catch (Exception e) {
            return true;
        }
    }

    /**
     * Parse token and extract claims with validation
     */
    private Claims parseToken(String token) {
        try {
            // Log information about the key being used
            PublicKey publicKey = rsaKeyManager.getCurrentPublicKey();
            log.debug("Using public key for validation: algorithm={}, format={}", 
                     publicKey.getAlgorithm(), publicKey.getFormat());
            
            return Jwts.parserBuilder()
                    .setSigningKey(publicKey)
                    .setAllowedClockSkewSeconds(jwtProperties.getClockSkewSeconds())
                    .requireIssuer(jwtProperties.getIssuer())
                    .requireAudience(jwtProperties.getAudience())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (Exception e) {
            log.error("Failed to parse token: {}", e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Build base claims for token
     */
    private Map<String, Object> buildBaseClaims(User user, TokenType tokenType) {
        Map<String, Object> claims = new HashMap<>();
        
        claims.put("userId", user.getId());
        claims.put("tokenType", tokenType.name());
        
        // Add roles for access tokens
        if (tokenType == TokenType.ACCESS) {
            List<String> roles = user.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .collect(Collectors.toList());
            claims.put("roles", roles);
        }
        
        return claims;
    }

    /**
     * Generate unique JWT ID
     */
    private String generateJti() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    /**
     * Extract token type from claims
     */
    private TokenType extractTokenType(Claims claims) {
        String typeStr = (String) claims.get("tokenType");
        try {
            return TokenType.valueOf(typeStr);
        } catch (Exception e) {
            return TokenType.ACCESS; // default fallback
        }
    }

    /**
     * Extract user ID from claims
     */
    private String extractUserId(Claims claims) {
        return (String) claims.get("userId");
    }

    /**
     * Extract roles from claims
     */
    @SuppressWarnings("unchecked")
    private List<String> extractRoles(Claims claims) {
        Object rolesObj = claims.get("roles");
        if (rolesObj instanceof List) {
            return (List<String>) rolesObj;
        }
        return Collections.emptyList();
    }
}