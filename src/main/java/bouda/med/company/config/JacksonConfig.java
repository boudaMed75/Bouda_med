package bouda.med.company.config;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/**
 * Jackson configuration to ensure proper deserialization of DTOs.
 * This configuration ensures that Lombok-annotated classes can be properly
 * deserialized by Jackson, especially those using @Builder pattern.
 */
@Configuration
public class JacksonConfig {

    /**
     * Primary ObjectMapper bean with configuration for handling Lombok @Builder classes.
     * This configuration ensures that Jackson can properly deserialize objects
     * that use the Lombok @Builder pattern.
     */
    @Bean
    @Primary
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        
        // Register Java 8 time module for proper LocalDateTime serialization
        mapper.registerModule(new JavaTimeModule());
        
        // Configure to allow deserialization of Lombok @Builder classes
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        mapper.configure(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES, false);
        
        // Use standard naming strategy
        mapper.setPropertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE);
        
        return mapper;
    }
}