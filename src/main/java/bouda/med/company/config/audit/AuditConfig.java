package bouda.med.company.config.audit;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Enhanced audit configuration for comprehensive audit trail management.
 * Integrates JPA auditing with Spring Security for automatic user tracking.
 * 
 * Note: The auditorAware bean is defined in ApplicationConfig.java to avoid conflicts.
 */
@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorAware", dateTimeProviderRef = "auditDateTimeProvider")
public class AuditConfig {
    
    /**
     * Custom date time provider for audit timestamps
     * Uses system default time zone for consistency
     */
    @Bean
    public org.springframework.data.auditing.DateTimeProvider auditDateTimeProvider() {
        return () -> java.util.Optional.of(java.time.LocalDateTime.now());
    }
    
    /**
     * ObjectMapper specifically configured for audit serialization
     * Handles Java 8 time types and formats dates consistently
     */
    @Bean("auditObjectMapper")
    public ObjectMapper auditObjectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        
        // Register Java 8 time module for proper LocalDateTime serialization
        mapper.registerModule(new JavaTimeModule());
        
        // Configure date/time formatting
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        
        // Configure for audit purposes - pretty print for readability
        mapper.enable(SerializationFeature.INDENT_OUTPUT);
        
        // Handle unknown properties gracefully
        mapper.configure(com.fasterxml.jackson.databind.DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        
        // Handle missing properties gracefully
        mapper.configure(com.fasterxml.jackson.databind.DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES, false);
        
        return mapper;
    }
}