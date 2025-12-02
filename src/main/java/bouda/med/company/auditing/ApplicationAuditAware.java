package bouda.med.company.auditing;

import bouda.med.company.user.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.AuditorAware;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Enhanced AuditorAware implementation for Spring Data JPA auditing.
 * Integrates with Spring Security to provide current user context.
 */
@Component
@Slf4j
public class ApplicationAuditAware implements AuditorAware<String> {
    
    @Override
    public Optional<String> getCurrentAuditor() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            
            log.debug("ApplicationAuditAware - Getting current auditor. Authentication: {}", 
                    authentication != null ? authentication.getClass().getSimpleName() : "null");
            
            if (authentication == null) {
                log.debug("ApplicationAuditAware - No authentication in SecurityContext");
                return Optional.empty();
            }
            
            if (!authentication.isAuthenticated()) {
                log.debug("ApplicationAuditAware - Authentication not authenticated: {}", authentication.isAuthenticated());
                return Optional.empty();
            }
            
            if (authentication instanceof AnonymousAuthenticationToken) {
                log.debug("ApplicationAuditAware - Anonymous authentication found");
                return Optional.empty();
            }
            
            Object principal = authentication.getPrincipal();
            log.debug("ApplicationAuditAware - Principal type: {}", 
                    principal != null ? principal.getClass().getSimpleName() : "null");
            
            if (principal instanceof User) {
                User user = (User) principal;
                String userId = user.getId();
                log.debug("ApplicationAuditAware - Found User principal with ID: {}", userId);
                return Optional.ofNullable(userId);
            } else if (principal instanceof UserDetails) {
                // Fallback for UserDetails that might not be our User entity
                UserDetails userDetails = (UserDetails) principal;
                String username = userDetails.getUsername();
                log.debug("ApplicationAuditAware - Found UserDetails principal with username: {}", username);
                // Return username as fallback auditor (could be email)
                return Optional.ofNullable(username);
            } else if (principal instanceof String) {
                // Some authentication mechanisms use String as principal
                String principalStr = (String) principal;
                log.debug("ApplicationAuditAware - Found String principal: {}", principalStr);
                return Optional.ofNullable(principalStr);
            } else {
                log.warn("ApplicationAuditAware - Unknown principal type: {}. Expected User, UserDetails, or String", 
                        principal != null ? principal.getClass().getName() : "null");
                if (principal != null) {
                    log.debug("ApplicationAuditAware - Principal toString: {}", principal.toString());
                }
                return Optional.empty();
            }
            
        } catch (ClassCastException e) {
            log.error("ApplicationAuditAware - ClassCastException when casting principal to User. " +
                     "Check that JWT filter sets User entity as principal", e);
            return Optional.empty();
        } catch (Exception e) {
            log.error("ApplicationAuditAware - Error getting current auditor from SecurityContext", e);
            return Optional.empty();
        }
    }
}