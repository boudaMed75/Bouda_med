package bouda.med.company.config.security;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Diagnostic controller for JWT key validation and troubleshooting
 */
@RestController
@RequestMapping("/api/v1/auth/diagnostic")
@RequiredArgsConstructor
@Slf4j
public class JwtDiagnosticController {

    private final JwtKeyValidator jwtKeyValidator;
    private final RsaKeyManager rsaKeyManager;

    /**
     * Validate current key configuration
     */
    @GetMapping("/keys")
    public ResponseEntity<Map<String, Object>> validateKeys() {
        log.info("Diagnostic endpoint: validating key configuration");
        
        JwtKeyValidator.ValidationResult result = jwtKeyValidator.validateKeyConfiguration();
        
        Map<String, Object> response = new HashMap<>();
        response.put("valid", result.isValid());
        response.put("message", result.getMessage());
        
        if (result.getError() != null) {
            response.put("error", result.getError());
        }
        
        if (result.getKeyId() != null) {
            response.put("keyId", result.getKeyId());
        }
        
        return ResponseEntity.ok(response);
    }

    /**
     * Validate a specific token
     */
    @PostMapping("/token")
    public ResponseEntity<Map<String, Object>> validateToken(@RequestBody TokenValidationRequest request) {
        log.info("Diagnostic endpoint: validating token");
        
        if (request.getToken() == null || request.getToken().isEmpty()) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("valid", false);
            errorResponse.put("message", "Token is required");
            return ResponseEntity.badRequest().body(errorResponse);
        }
        
        JwtKeyValidator.ValidationResult result = jwtKeyValidator.validateToken(request.getToken());
        
        Map<String, Object> response = new HashMap<>();
        response.put("valid", result.isValid());
        response.put("message", result.getMessage());
        
        if (result.getError() != null) {
            response.put("error", result.getError());
        }
        
        if (result.getSubject() != null) {
            response.put("subject", result.getSubject());
        }
        
        if (result.getIssuer() != null) {
            response.put("issuer", result.getIssuer());
        }
        
        if (result.getAudience() != null) {
            response.put("audience", result.getAudience());
        }
        
        return ResponseEntity.ok(response);
    }

    /**
     * Refresh keys from configuration
     */
    @PostMapping("/refresh-keys")
    public ResponseEntity<Map<String, Object>> refreshKeys() {
        log.info("Diagnostic endpoint: refreshing keys");
        
        try {
            rsaKeyManager.refreshKeys();
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Keys refreshed successfully");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Failed to refresh keys", e);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to refresh keys: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    /**
     * Request DTO for token validation
     */
    public static class TokenValidationRequest {
        private String token;

        public String getToken() {
            return token;
        }

        public void setToken(String token) {
            this.token = token;
        }
    }
}