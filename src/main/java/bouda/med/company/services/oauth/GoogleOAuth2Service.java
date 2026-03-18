package bouda.med.company.services.oauth;

import bouda.med.company.user.User;
import bouda.med.company.user.UserDao;
import bouda.med.company.user.Role;
import bouda.med.company.config.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Google OAuth2 Service
 * Handles Google OAuth2 authentication, user creation, and JWT token generation
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class GoogleOAuth2Service {

    private final UserDao userDao;
    private final JwtService jwtService;

    /**
     * Process Google OAuth2 user information
     * Creates new user or updates existing user, then generates JWT tokens
     */
    public GoogleAuthResponse processGoogleUser(Map<String, Object> googleUserInfo) {
        try {
            // Extract user information from Google
            String googleId = (String) googleUserInfo.get("sub");
        String email = (String) googleUserInfo.get("email");
        String firstName = (String) googleUserInfo.get("given_name");
        String lastName = (String) googleUserInfo.get("family_name");
        String picture = (String) googleUserInfo.get("picture");
        Boolean emailVerified = (Boolean) googleUserInfo.get("email_verified");
        
        // Fallback for name if given_name/family_name are not available
        if (firstName == null && googleUserInfo.get("name") != null) {
            String fullName = (String) googleUserInfo.get("name");
            String[] nameParts = fullName.split(" ", 2);
            firstName = nameParts[0];
            if (nameParts.length > 1) {
                lastName = nameParts[1];
            }
        }

        log.info("Processing Google OAuth2 user: {} ({})", email, googleId);

            // Find existing user or create new one
            User user = findOrCreateGoogleUser(googleId, email, firstName, lastName, picture, emailVerified);

            // Generate JWT tokens
            String accessToken = jwtService.generateToken(user);
            String refreshToken = jwtService.generateRefreshToken(user);

            log.info("Successfully authenticated Google user: {}", email);

            return GoogleAuthResponse.builder()
                    .success(true)
                    .user(user)
                    .accessToken(accessToken)
                    .refreshToken(refreshToken)
                    .message("Google authentication successful")
                    .isNewUser(user.getCode() == null) // New users won't have internal code yet
                    .build();

        } catch (Exception e) {
            log.error("Error processing Google OAuth2 user", e);
            return GoogleAuthResponse.builder()
                    .success(false)
                    .message("Google authentication failed: " + e.getMessage())
                    .build();
        }
    }

    /**
     * Find existing user by Google ID or email, or create new user
     */
    private User findOrCreateGoogleUser(String googleId, String email, String firstName, 
                                       String lastName, String picture, Boolean emailVerified) {
        
        // First, try to find user by Google ID
        Optional<User> existingByGoogleId = userDao.findByGoogleId(googleId);
        if (existingByGoogleId.isPresent()) {
            User user = existingByGoogleId.get();
            updateGoogleUserInfo(user, firstName, lastName, picture, emailVerified);
            return userDao.save(user);
        }

        // Then, try to find user by email (existing user linking Google account)
        Optional<User> existingByEmail = userDao.findByEmail(email);
        if (existingByEmail.isPresent()) {
            User user = existingByEmail.get();
            linkGoogleAccount(user, googleId, picture, emailVerified);
            return userDao.save(user);
        }

        // Create new user
        return createNewGoogleUser(googleId, email, firstName, lastName, picture, emailVerified);
    }

    /**
     * Create new user from Google OAuth2 information
     */
    private User createNewGoogleUser(String googleId, String email, String firstName, 
                                    String lastName, String picture, Boolean emailVerified) {
        
        User newUser = User.builder()
                .id(UUID.randomUUID().toString())
                .email(email)
                .nom(lastName != null ? lastName : "")
                .prenom(firstName != null ? firstName : "")
                .googleId(googleId)
                .provider("google")
                .profilePicture(picture)
                .emailVerified(emailVerified != null ? emailVerified : false)
                .is_active(true)
                .role(Role.USER) // Default role for OAuth users
                // Note: passWord is null for OAuth users
                // Note: code will be generated later by admin if needed
                .build();

        User savedUser = userDao.save(newUser);
        log.info("Created new Google user: {} ({})", email, savedUser.getId());
        return savedUser;
    }

    /**
     * Update existing user's Google information
     */
    private void updateGoogleUserInfo(User user, String firstName, String lastName, 
                                     String picture, Boolean emailVerified) {
        
        // Update user information from Google
        if (firstName != null && !firstName.equals(user.getPrenom())) {
            user.setPrenom(firstName);
        }
        if (lastName != null && !lastName.equals(user.getNom())) {
            user.setNom(lastName);
        }
        if (picture != null) {
            user.setProfilePicture(picture);
        }
        if (emailVerified != null) {
            user.setEmailVerified(emailVerified);
        }

        log.info("Updated Google user information: {}", user.getEmail());
    }

    /**
     * Link Google account to existing user
     */
    private void linkGoogleAccount(User user, String googleId, String picture, Boolean emailVerified) {
        user.setGoogleId(googleId);
        user.setProvider("google");
        if (picture != null) {
            user.setProfilePicture(picture);
        }
        if (emailVerified != null) {
            user.setEmailVerified(emailVerified);
        }

        log.info("Linked Google account to existing user: {}", user.getEmail());
    }

    /**
     * Process Google OAuth2 user information and return just the User object
     */
    public User processGoogleUserOnly(Map<String, Object> googleUserInfo) {
        // Extract user information from Google
        String googleId = (String) googleUserInfo.get("sub");
        String email = (String) googleUserInfo.get("email");
        String firstName = (String) googleUserInfo.get("given_name");
        String lastName = (String) googleUserInfo.get("family_name");
        String picture = (String) googleUserInfo.get("picture");
        Boolean emailVerified = (Boolean) googleUserInfo.get("email_verified");
        
        // Fallback for name if given_name/family_name are not available
        if (firstName == null && googleUserInfo.get("name") != null) {
            String fullName = (String) googleUserInfo.get("name");
            String[] nameParts = fullName.split(" ", 2);
            firstName = nameParts[0];
            if (nameParts.length > 1) {
                lastName = nameParts[1];
            }
        }

        log.info("Processing Google OAuth2 user: {} ({})", email, googleId);

        // Find existing user or create new one
        return findOrCreateGoogleUser(googleId, email, firstName, lastName, picture, emailVerified);
    }

    /**
     * Response DTO for Google authentication
     */
    public static class GoogleAuthResponse {
        private boolean success;
        private String message;
        private User user;
        private String accessToken;
        private String refreshToken;
        private boolean isNewUser;

        // Builder pattern
        public static GoogleAuthResponseBuilder builder() {
            return new GoogleAuthResponseBuilder();
        }

        // Getters and setters
        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
        public User getUser() { return user; }
        public String getAccessToken() { return accessToken; }
        public String getRefreshToken() { return refreshToken; }
        public boolean isNewUser() { return isNewUser; }

        public void setSuccess(boolean success) { this.success = success; }
        public void setMessage(String message) { this.message = message; }
        public void setUser(User user) { this.user = user; }
        public void setAccessToken(String accessToken) { this.accessToken = accessToken; }
        public void setRefreshToken(String refreshToken) { this.refreshToken = refreshToken; }
        public void setNewUser(boolean newUser) { isNewUser = newUser; }

        // Builder class
        public static class GoogleAuthResponseBuilder {
            private boolean success;
            private String message;
            private User user;
            private String accessToken;
            private String refreshToken;
            private boolean isNewUser;

            public GoogleAuthResponseBuilder success(boolean success) {
                this.success = success;
                return this;
            }

            public GoogleAuthResponseBuilder message(String message) {
                this.message = message;
                return this;
            }

            public GoogleAuthResponseBuilder user(User user) {
                this.user = user;
                return this;
            }

            public GoogleAuthResponseBuilder accessToken(String accessToken) {
                this.accessToken = accessToken;
                return this;
            }

            public GoogleAuthResponseBuilder refreshToken(String refreshToken) {
                this.refreshToken = refreshToken;
                return this;
            }

            public GoogleAuthResponseBuilder isNewUser(boolean isNewUser) {
                this.isNewUser = isNewUser;
                return this;
            }

            public GoogleAuthResponse build() {
                GoogleAuthResponse response = new GoogleAuthResponse();
                response.success = this.success;
                response.message = this.message;
                response.user = this.user;
                response.accessToken = this.accessToken;
                response.refreshToken = this.refreshToken;
                response.isNewUser = this.isNewUser;
                return response;
            }
        }
    }
}