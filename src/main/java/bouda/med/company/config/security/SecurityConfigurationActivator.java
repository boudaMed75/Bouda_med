package bouda.med.company.config.security;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Configuration activator for enterprise security features.
 * Validates security configuration on application startup.
 */
@Configuration
@EnableConfigurationProperties(JwtProperties.class)
@EnableScheduling
@RequiredArgsConstructor
@Slf4j
public class SecurityConfigurationActivator {

    private final JwtProperties jwtProperties;
    private final RsaKeyManager rsaKeyManager;

    /**
     * Validate security configuration on startup
     */
    @Bean
    public CommandLineRunner validateSecurityConfiguration() {
        return args -> {
            log.info("Validating enterprise security configuration...");
            
            // Validate JWT properties
            validateJwtProperties();
            
            // Validate RSA keys
            rsaKeyManager.validateKeys();
            
            log.info("Enterprise security configuration validated successfully");
            log.info("Access token TTL: {}", jwtProperties.getAccessToken().getTtl());
            log.info("Refresh token TTL: {}", jwtProperties.getRefreshToken().getTtl());
            log.info("Token rotation enabled: {}", jwtProperties.getRefreshToken().isRotationEnabled());
            log.info("Reuse detection enabled: {}", jwtProperties.getRefreshToken().isReuseDetectionEnabled());
        };
    }

    private void validateJwtProperties() {
        if (jwtProperties.getIssuer() == null || jwtProperties.getIssuer().trim().isEmpty()) {
            throw new IllegalStateException("JWT issuer must be configured");
        }
        
        if (jwtProperties.getAudience() == null || jwtProperties.getAudience().trim().isEmpty()) {
            throw new IllegalStateException("JWT audience must be configured");
        }
        
        if (jwtProperties.getAccessToken().getTtl().toMinutes() > 60) {
            log.warn("Access token TTL is longer than 60 minutes - consider reducing for better security");
        }
        
        if (jwtProperties.getRefreshToken().getTtl().toDays() > 30) {
            log.warn("Refresh token TTL is longer than 30 days - consider reducing for better security");
        }
    }
}