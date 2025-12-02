package bouda.med.company.config.security;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * OAuth2 Test Controller
 * Provides endpoints to test OAuth2 configuration and diagnose issues
 */
@RestController
@RequestMapping("/api/v1/auth/oauth2/test")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"})
public class OAuth2TestController {

    @Value("${oauth2.google.client-id}")
    private String googleClientId;

    /**
     * Test endpoint to verify OAuth2 configuration
     * GET /api/v1/auth/oauth2/test/ping
     */
    @GetMapping("/ping")
    public ResponseEntity<Map<String, Object>> ping() {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "OAuth2 test endpoint is working");
        response.put("timestamp", System.currentTimeMillis());
        
        return ResponseEntity.ok(response);
    }

    /**
     * Test endpoint to verify Google client configuration
     * GET /api/v1/auth/oauth2/test/config
     */
    @GetMapping("/config")
    public ResponseEntity<Map<String, Object>> getConfig() {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("googleClientId", googleClientId);
        response.put("clientIdLength", googleClientId != null ? googleClientId.length() : 0);
        
        return ResponseEntity.ok(response);
    }

    /**
     * Test endpoint to verify request structure
     * POST /api/v1/auth/oauth2/test/echo
     */
    @PostMapping("/echo")
    public ResponseEntity<Map<String, Object>> echo(@RequestBody Map<String, Object> request) {
        log.info("Received request: {}", request);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("received", request);
        response.put("message", "Request received successfully");
        
        return ResponseEntity.ok(response);
    }
}