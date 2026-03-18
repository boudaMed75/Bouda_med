package bouda.med.company.controller.Auth;

import bouda.med.company.services.oauth.GoogleOAuth2Service;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.google.api.client.http.GenericUrl;
import com.google.api.client.http.HttpRequest;
import com.google.api.client.http.HttpResponse;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.JsonObjectParser;
import com.google.api.client.json.gson.GsonFactory;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth/oauth2")
@RequiredArgsConstructor
@Slf4j
public class GoogleAuthController {

    private final GoogleOAuth2Service googleOAuth2Service;

    /**
     * Authenticate user using Google access token
     * POST /api/v1/auth/oauth2/google
     */
    @PostMapping("/google/verify")
    public ResponseEntity<Map<String, Object>> authenticateWithGoogle(@RequestBody GoogleAccessTokenRequest request) {
        try {
            log.info("Authenticating with Google access token...");
            
            // Check if access token is provided
            if (request.getAccessToken() == null || request.getAccessToken().isEmpty()) {
                log.warn("No Google access token provided");
                return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "Google access token is required"
                ));
            }

            // Exchange access token for user info
            return exchangeAccessToken(request.getAccessToken());

        } catch (Exception e) {
            log.error("Error authenticating with Google access token", e);
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", "Google authentication failed: " + e.getMessage()
            ));
        }
    }

    /**
     * Exchange access token for user info
     */
    private ResponseEntity<Map<String, Object>> exchangeAccessToken(String accessToken) {
        try {
            log.debug("Exchanging access token for user info");
            
            // Create HTTP request to Google userinfo endpoint
            String userInfoUrl = "https://www.googleapis.com/oauth2/v3/userinfo";
            
            // Using Google HTTP client
            NetHttpTransport transport = new NetHttpTransport();
            GsonFactory gsonFactory = GsonFactory.getDefaultInstance();
            
            // Make request to Google userinfo endpoint
            GenericUrl url = new GenericUrl(userInfoUrl);
            HttpRequest request = transport.createRequestFactory().buildGetRequest(url);
            request.getHeaders().setAuthorization("Bearer " + accessToken);
            request.setParser(new JsonObjectParser(gsonFactory));
            
            HttpResponse response = request.execute();
            GoogleUserInfo userInfo = response.parseAs(GoogleUserInfo.class);
            
            // Validate required fields
            if (userInfo.getSub() == null || userInfo.getEmail() == null) {
                log.warn("Invalid user info response from Google");
                return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "Invalid user information received from Google"
                ));
            }
            
            // Convert to map format expected by GoogleOAuth2Service
            Map<String, Object> googleUserInfo = new HashMap<>();
            googleUserInfo.put("sub", userInfo.getSub());
            googleUserInfo.put("email", userInfo.getEmail());
            googleUserInfo.put("given_name", userInfo.getGivenName());
            googleUserInfo.put("family_name", userInfo.getFamilyName());
            googleUserInfo.put("picture", userInfo.getPicture());
            googleUserInfo.put("email_verified", userInfo.getEmailVerified());
            googleUserInfo.put("name", userInfo.getName());
            
            // Process user authentication
            GoogleOAuth2Service.GoogleAuthResponse authResponse = 
                googleOAuth2Service.processGoogleUser(googleUserInfo);

            if (authResponse.isSuccess()) {
                Map<String, Object> responseMap = new HashMap<>();
                responseMap.put("success", true);
                responseMap.put("message", authResponse.getMessage());
                responseMap.put("accessToken", authResponse.getAccessToken());
                responseMap.put("refreshToken", authResponse.getRefreshToken());
                responseMap.put("isNewUser", authResponse.isNewUser());
                
                // User info (without sensitive data)
                Map<String, Object> userInfoMap = new HashMap<>();
                userInfoMap.put("id", authResponse.getUser().getId());
                userInfoMap.put("email", authResponse.getUser().getEmail());
                userInfoMap.put("nom", authResponse.getUser().getNom());
                userInfoMap.put("prenom", authResponse.getUser().getPrenom());
                userInfoMap.put("role", authResponse.getUser().getRole().name());
                userInfoMap.put("profilePicture", authResponse.getUser().getProfilePicture());
                userInfoMap.put("provider", authResponse.getUser().getProvider());
                
                responseMap.put("user", userInfoMap);
                
                log.info("Google authentication successful for user: {}", authResponse.getUser().getEmail());
                return ResponseEntity.ok(responseMap);
            } else {
                log.warn("Google authentication failed: {}", authResponse.getMessage());
                return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", authResponse.getMessage()
                ));
            }
        } catch (IOException e) {
            log.error("Error calling Google userinfo API", e);
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", "Failed to verify Google access token. The token may be invalid or expired."
            ));
        } catch (Exception e) {
            log.error("Error exchanging access token", e);
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", "Access token exchange failed: " + e.getMessage()
            ));
        }
    }

    /**
     * Request DTO for Google access token
     */
    @Data
    public static class GoogleAccessTokenRequest {
        @JsonProperty("access_token")
        private String accessToken;

        public GoogleAccessTokenRequest() {}
        
        public GoogleAccessTokenRequest(String accessToken) {
            this.accessToken = accessToken;
        }
    }

    /**
     * Google User Info DTO
     * Maps the response from Google's userinfo endpoint
     */
    @Data
    public static class GoogleUserInfo {
        @com.google.api.client.util.Key
        private String sub;           // Google user ID
        
        @com.google.api.client.util.Key
        private String name;          // Full name
        
        @com.google.api.client.util.Key("given_name")
        private String givenName;     // First name
        
        @com.google.api.client.util.Key("family_name")
        private String familyName;    // Last name
        
        @com.google.api.client.util.Key
        private String picture;       // Profile picture URL
        
        @com.google.api.client.util.Key
        private String email;         // Email address
        
        @com.google.api.client.util.Key("email_verified")
        private Boolean emailVerified; // Email verification status
        
        @com.google.api.client.util.Key
        private String locale;        // Locale
    }
}