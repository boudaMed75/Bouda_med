package bouda.med.company.security;

import org.springframework.data.domain.AuditorAware;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class SecurityUtils {

    private final AuditorAware<String> auditorAware;

    public SecurityUtils(AuditorAware<String> auditorAware) {
        this.auditorAware = auditorAware;
    }

    public Optional<String> getCurrentUserId() {
        return auditorAware.getCurrentAuditor();
    }

    public String getCurrentUserIdOrThrow() {
        return getCurrentUserId()
                .orElseThrow(() -> new SecurityException("User not authenticated"));
    }
}