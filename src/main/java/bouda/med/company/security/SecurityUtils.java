package bouda.med.company.security;

import bouda.med.company.user.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Enhanced SecurityUtils for reliable user authentication context access.
 * Provides direct Spring Security context integration with comprehensive debugging.
 */
@Component
@Slf4j
public class SecurityUtils {

    /**
     * Get the current authenticated user ID.
     * Returns empty Optional if user is not authenticated.
     */
    public Optional<String> getCurrentUserId() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            
            log.debug("Getting current user ID - Authentication: {}", 
                    authentication != null ? authentication.getClass().getSimpleName() : "null");
            
            if (authentication == null) {
                log.debug("No authentication found in SecurityContext");
                return Optional.empty();
            }
            
            if (!authentication.isAuthenticated()) {
                log.debug("Authentication is not authenticated: {}", authentication.isAuthenticated());
                return Optional.empty();
            }
            
            if (authentication instanceof AnonymousAuthenticationToken) {
                log.debug("Anonymous authentication found");
                return Optional.empty();
            }
            
            Object principal = authentication.getPrincipal();
            log.debug("Principal type: {}", principal != null ? principal.getClass().getSimpleName() : "null");
            
            if (principal instanceof User) {
                User user = (User) principal;
                String userId = user.getId();
                log.debug("Found User principal with ID: {}", userId);
                return Optional.ofNullable(userId);
            } else if (principal instanceof UserDetails) {
                // Fallback for UserDetails that might not be our User entity
                UserDetails userDetails = (UserDetails) principal;
                String username = userDetails.getUsername();
                log.debug("Found UserDetails principal with username: {}", username);
                // For fallback, you might want to look up the user by email/username
                return Optional.ofNullable(username);
            } else if (principal instanceof String) {
                // Some authentication mechanisms use String as principal
                String principalStr = (String) principal;
                log.debug("Found String principal: {}", principalStr);
                return Optional.ofNullable(principalStr);
            } else {
                log.warn("Unknown principal type: {}. Expected User, UserDetails, or String", 
                        principal != null ? principal.getClass().getName() : "null");
                return Optional.empty();
            }
            
        } catch (Exception e) {
            log.error("Error getting current user ID from SecurityContext", e);
            return Optional.empty();
        }
    }

    /**
     * Get the current authenticated user ID, throwing exception if not authenticated.
     * 
     * @return Current user ID
     * @throws SecurityException if user is not authenticated
     */
    public String getCurrentUserIdOrThrow() {
        return getCurrentUserId()
                .orElseThrow(() -> new SecurityException("User not authenticated"));
    }

    /**
     * Get the current authenticated user entity.
     * Returns empty Optional if user is not authenticated or principal is not User entity.
     */
    public Optional<User> getCurrentUser() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            
            if (authentication == null || !authentication.isAuthenticated() ||
                authentication instanceof AnonymousAuthenticationToken) {
                return Optional.empty();
            }
            
            Object principal = authentication.getPrincipal();
            if (principal instanceof User) {
                return Optional.of((User) principal);
            }
            
            log.debug("Principal is not User entity: {}", 
                    principal != null ? principal.getClass().getSimpleName() : "null");
            return Optional.empty();
            
        } catch (Exception e) {
            log.error("Error getting current user from SecurityContext", e);
            return Optional.empty();
        }
    }

    /**
     * Get the current authenticated user entity, throwing exception if not found.
     * 
     * @return Current User entity
     * @throws SecurityException if user is not authenticated or not User entity
     */
    public User getCurrentUserOrThrow() {
        return getCurrentUser()
                .orElseThrow(() -> new SecurityException("User not authenticated or not User entity"));
    }

    /**
     * Check if current user is authenticated.
     */
    public boolean isAuthenticated() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && 
               authentication.isAuthenticated() && 
               !(authentication instanceof AnonymousAuthenticationToken);
    }

    /**
     * Get authentication details for debugging purposes.
     */
    public String getAuthenticationDebugInfo() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            return "No authentication in SecurityContext";
        }
        
        StringBuilder debug = new StringBuilder();
        debug.append("Authentication Type: ").append(authentication.getClass().getSimpleName()).append("\n");
        debug.append("Is Authenticated: ").append(authentication.isAuthenticated()).append("\n");
        debug.append("Principal Type: ").append(
                authentication.getPrincipal() != null ? 
                authentication.getPrincipal().getClass().getSimpleName() : "null").append("\n");
        debug.append("Principal: ").append(authentication.getPrincipal()).append("\n");
        debug.append("Authorities: ").append(authentication.getAuthorities());
        
        return debug.toString();
    }
}