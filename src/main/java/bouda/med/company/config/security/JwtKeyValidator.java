package bouda.med.company.config.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.security.PrivateKey;
import java.security.PublicKey;
import java.util.Date;

/**
 * Diagnostic tool to validate JWT key configuration and token verification
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class JwtKeyValidator {

    private final RsaKeyManager rsaKeyManager;

    /**
     * Validate that the current keys can properly sign and verify tokens
     */
    public ValidationResult validateKeyConfiguration() {
        try {
            log.info("Starting JWT key configuration validation...");
            
            // Get current key pair
            RsaKeyManager.KeyPair keyPair = rsaKeyManager.getCurrentKeyPair();
            PrivateKey privateKey = keyPair.getPrivateKey();
            PublicKey publicKey = keyPair.getPublicKey();
            String keyId = keyPair.getKeyId();
            
            log.info("Current key ID: {}", keyId);
            log.info("Private key algorithm: {}", privateKey.getAlgorithm());
            log.info("Public key algorithm: {}", publicKey.getAlgorithm());
            
            // Create a simple test token
            String testToken = Jwts.builder()
                    .setHeaderParam("kid", keyId)
                    .setHeaderParam("typ", "JWT")
                    .setSubject("test@example.com")
                    .setIssuer("bouda-med-api")
                    .setAudience("bouda-med-client")
                    .setIssuedAt(new Date())
                    .setExpiration(new Date(System.currentTimeMillis() + 3600000)) // 1 hour
                    .signWith(privateKey, io.jsonwebtoken.SignatureAlgorithm.RS256)
                    .compact();
            
            log.info("Test token generated successfully");
            
            // Try to parse the test token
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(publicKey)
                    .requireIssuer("bouda-med-api")
                    .requireAudience("bouda-med-client")
                    .build()
                    .parseClaimsJws(testToken)
                    .getBody();
            
            log.info("Test token validated successfully");
            log.info("Claims subject: {}", claims.getSubject());
            
            return ValidationResult.builder()
                    .valid(true)
                    .message("Key configuration is valid")
                    .keyId(keyId)
                    .build();
                    
        } catch (Exception e) {
            log.error("Key configuration validation failed", e);
            return ValidationResult.builder()
                    .valid(false)
                    .message("Key configuration validation failed: " + e.getMessage())
                    .error(e.getClass().getSimpleName() + ": " + e.getMessage())
                    .build();
        }
    }
    
    /**
     * Validate a specific token against current keys
     */
    public ValidationResult validateToken(String token) {
        try {
            log.info("Validating token with current keys...");
            
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(rsaKeyManager.getCurrentPublicKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
            
            log.info("Token validated successfully");
            log.info("Token subject: {}", claims.getSubject());
            log.info("Token issuer: {}", claims.getIssuer());
            log.info("Token audience: {}", claims.getAudience());
            
            return ValidationResult.builder()
                    .valid(true)
                    .message("Token validated successfully")
                    .subject(claims.getSubject())
                    .issuer(claims.getIssuer())
                    .audience(claims.getAudience())
                    .build();
                    
        } catch (Exception e) {
            log.error("Token validation failed", e);
            return ValidationResult.builder()
                    .valid(false)
                    .message("Token validation failed: " + e.getMessage())
                    .error(e.getClass().getSimpleName() + ": " + e.getMessage())
                    .build();
        }
    }
    
    /**
     * Result class for validation operations
     */
    public static class ValidationResult {
        private final boolean valid;
        private final String message;
        private final String error;
        private final String keyId;
        private final String subject;
        private final String issuer;
        private final String audience;
        
        private ValidationResult(Builder builder) {
            this.valid = builder.valid;
            this.message = builder.message;
            this.error = builder.error;
            this.keyId = builder.keyId;
            this.subject = builder.subject;
            this.issuer = builder.issuer;
            this.audience = builder.audience;
        }
        
        public static Builder builder() {
            return new Builder();
        }
        
        public boolean isValid() { return valid; }
        public String getMessage() { return message; }
        public String getError() { return error; }
        public String getKeyId() { return keyId; }
        public String getSubject() { return subject; }
        public String getIssuer() { return issuer; }
        public String getAudience() { return audience; }
        
        public static class Builder {
            private boolean valid;
            private String message;
            private String error;
            private String keyId;
            private String subject;
            private String issuer;
            private String audience;
            
            public Builder valid(boolean valid) { this.valid = valid; return this; }
            public Builder message(String message) { this.message = message; return this; }
            public Builder error(String error) { this.error = error; return this; }
            public Builder keyId(String keyId) { this.keyId = keyId; return this; }
            public Builder subject(String subject) { this.subject = subject; return this; }
            public Builder issuer(String issuer) { this.issuer = issuer; return this; }
            public Builder audience(String audience) { this.audience = audience; return this; }
            
            public ValidationResult build() {
                return new ValidationResult(this);
            }
        }
    }
}