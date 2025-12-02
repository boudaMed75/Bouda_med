package bouda.med.company.debug;

import bouda.med.company.security.SecurityUtils;
import bouda.med.company.user.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.AuditorAware;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Debug controller for testing authentication and SecurityUtils functionality.
 * Use this to verify that user authentication is working properly.
 * 
 * IMPORTANT: Remove or secure this controller in production!
 */
@RestController
@RequestMapping("/api/v1/debug/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthDebugController {

    private final SecurityUtils securityUtils;
    private final AuditorAware<String> auditorAware;

    /**
     * Debug endpoint to check authentication status and user details.
     * Accessible to any authenticated user.
     */
    @GetMapping("/status")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Map<String, Object>> getAuthStatus() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Test SecurityUtils methods
            response.put("isAuthenticated", securityUtils.isAuthenticated());
            
            Optional<String> userId = securityUtils.getCurrentUserId();
            response.put("currentUserId", userId.orElse("null"));
            response.put("hasUserId", userId.isPresent());
            
            Optional<User> user = securityUtils.getCurrentUser();
            response.put("hasUser", user.isPresent());
            if (user.isPresent()) {
                User currentUser = user.get();
                Map<String, Object> userInfo = new HashMap<>();
                userInfo.put("id", currentUser.getId());
                userInfo.put("email", currentUser.getEmail());
                userInfo.put("nom", currentUser.getNom());
                userInfo.put("prenom", currentUser.getPrenom());
                userInfo.put("role", currentUser.getRole().name());
                response.put("userDetails", userInfo);
            }
            
            // Test AuditorAware
            Optional<String> auditor = auditorAware.getCurrentAuditor();
            response.put("currentAuditor", auditor.orElse("null"));
            response.put("hasAuditor", auditor.isPresent());
            
            // Authentication debug info
            response.put("authDebugInfo", securityUtils.getAuthenticationDebugInfo());
            
            response.put("status", "SUCCESS");
            log.info("Auth debug check successful for user: {}", userId.orElse("unknown"));
            
        } catch (Exception e) {
            log.error("Error in auth debug endpoint", e);
            response.put("status", "ERROR");
            response.put("error", e.getMessage());
            response.put("errorType", e.getClass().getSimpleName());
        }
        
        return ResponseEntity.ok(response);
    }

    /**
     * Test getCurrentUserIdOrThrow method.
     */
    @GetMapping("/user-id-or-throw")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Map<String, Object>> testGetUserIdOrThrow() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            String userId = securityUtils.getCurrentUserIdOrThrow();
            response.put("userId", userId);
            response.put("status", "SUCCESS");
            log.info("getCurrentUserIdOrThrow successful: {}", userId);
        } catch (SecurityException e) {
            log.warn("getCurrentUserIdOrThrow failed: {}", e.getMessage());
            response.put("status", "SECURITY_ERROR");
            response.put("error", e.getMessage());
        } catch (Exception e) {
            log.error("Unexpected error in getCurrentUserIdOrThrow", e);
            response.put("status", "ERROR");
            response.put("error", e.getMessage());
            response.put("errorType", e.getClass().getSimpleName());
        }
        
        return ResponseEntity.ok(response);
    }

    /**
     * Test getCurrentUserOrThrow method.
     */
    @GetMapping("/user-or-throw")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Map<String, Object>> testGetUserOrThrow() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            User user = securityUtils.getCurrentUserOrThrow();
            Map<String, Object> userInfo = new HashMap<>();
            userInfo.put("id", user.getId());
            userInfo.put("email", user.getEmail());
            userInfo.put("nom", user.getNom());
            userInfo.put("prenom", user.getPrenom());
            userInfo.put("role", user.getRole().name());
            
            response.put("user", userInfo);
            response.put("status", "SUCCESS");
            log.info("getCurrentUserOrThrow successful for user: {}", user.getId());
        } catch (SecurityException e) {
            log.warn("getCurrentUserOrThrow failed: {}", e.getMessage());
            response.put("status", "SECURITY_ERROR");
            response.put("error", e.getMessage());
        } catch (Exception e) {
            log.error("Unexpected error in getCurrentUserOrThrow", e);
            response.put("status", "ERROR");
            response.put("error", e.getMessage());
            response.put("errorType", e.getClass().getSimpleName());
        }
        
        return ResponseEntity.ok(response);
    }

    /**
     * Admin-only endpoint to verify role-based access.
     */
    @GetMapping("/admin-test")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> adminTest() {
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Admin access successful");
        response.put("userId", securityUtils.getCurrentUserId().orElse("unknown"));
        response.put("timestamp", java.time.Instant.now().toString());
        
        return ResponseEntity.ok(response);
    }
}