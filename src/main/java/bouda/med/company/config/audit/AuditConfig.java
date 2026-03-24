package bouda.med.company.config.audit;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

import bouda.med.company.auditing.ApplicationAuditAware;

@Configuration
@EnableJpaAuditing(auditorAwareRef = "applicationAuditAware")
public class AuditConfig {
    
    @Bean
    public ApplicationAuditAware applicationAuditAware() {
        return new ApplicationAuditAware();
    }
}