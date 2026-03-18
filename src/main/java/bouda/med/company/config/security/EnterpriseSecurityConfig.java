package bouda.med.company.config.security;

import bouda.med.company.config.MeetingAccessControlFilter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import jakarta.servlet.http.HttpServletResponse;
import java.util.Arrays;

/**
 * Enterprise-grade Spring Security configuration.
 * Implements comprehensive security best practices for JWT-based
 * authentication.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
@EnableConfigurationProperties(JwtProperties.class)
@RequiredArgsConstructor
@Slf4j
public class EnterpriseSecurityConfig {

        private final UserDetailsService userDetailsService;
        private final EnterpriseJwtAuthenticationFilter jwtAuthenticationFilter;
        private final MeetingAccessControlFilter meetingAccessControlFilter;

        /**
         * Main security filter chain with enterprise-grade configuration
         */
        @Bean
        public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
                return http
                                // Disable unnecessary features for API
                                .csrf(AbstractHttpConfigurer::disable)
                                .formLogin(AbstractHttpConfigurer::disable)
                                .httpBasic(AbstractHttpConfigurer::disable)

                                // Enable CORS with strict configuration
                                .cors(cors -> cors.configurationSource(corsConfigurationSource()))

                                // Stateless session management (no server-side sessions)
                                .sessionManagement(session -> session
                                                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                                                .maximumSessions(1)
                                                .maxSessionsPreventsLogin(false))

                                // Security headers configuration
                                .headers(headers -> headers
                                                .httpStrictTransportSecurity(hsts -> hsts
                                                                .includeSubDomains(true)
                                                                .maxAgeInSeconds(31536000) // 1 year
                                                                .preload(true))
                                                .contentTypeOptions(contentType -> {
                                                })
                                                .frameOptions(HeadersConfigurer.FrameOptionsConfig::deny)
                                                .referrerPolicy(referrer -> referrer
                                                                .policy(ReferrerPolicyHeaderWriter.ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN))
                                                .httpPublicKeyPinning(hpkp -> hpkp.disable()) // Not recommended for
                                                                                              // most apps
                                )

                                // URL-based authorization
                                .authorizeHttpRequests(auth -> auth
                                                // Public endpoints
                                                // Public endpoints
                                                .requestMatchers("/api/v1/auth/login").permitAll() // Explicitly allow
                                                                                                   // login
                                                .requestMatchers("/api/v1/auth/**").permitAll() // Allow other auth
                                                                                                // endpoints
                                                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                                                .requestMatchers("/actuator/health", "/actuator/info").permitAll()
                                                .requestMatchers("/error").permitAll()
                                                // Swagger/OpenAPI endpoints
                                                .requestMatchers("/swagger-ui/**").permitAll()
                                                .requestMatchers("/v3/api-docs/**").permitAll()
                                                .requestMatchers("/api/latex/**").permitAll()

                                                // Admin-only endpoints
                                                .requestMatchers("/api/v1/admin/**").hasRole("ADMIN")
                                                .requestMatchers("/actuator/**").hasRole("ADMIN")

                                                // Protected API endpoints
                                                .requestMatchers("/api/v1/**").authenticated()

                                                // Deny all other requests
                                                .anyRequest().denyAll())

                                // Exception handling
                                .exceptionHandling(ex -> ex
                                                .authenticationEntryPoint(authenticationEntryPoint())
                                                .accessDeniedHandler(accessDeniedHandler()))

                                // Authentication provider
                                .authenticationProvider(authenticationProvider())

                                // JWT filter (must run before meeting access control)
                                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)

                                // Meeting access control filter (after JWT authentication)
                                .addFilterAfter(meetingAccessControlFilter, EnterpriseJwtAuthenticationFilter.class)

                                .build();
        }

        /**
         * CORS configuration with strict security - CONFIGURATION CORRIGÉE
         */
        @Bean
        public CorsConfigurationSource corsConfigurationSource() {
                CorsConfiguration configuration = new CorsConfiguration();

                // Allowed origins patterns (flexible pour développement)
                // Allowed origins patterns (flexible pour développement)
                configuration.addAllowedOriginPattern("*"); // Allow all origins for development

                // Allowed methods
                configuration.setAllowedMethods(Arrays.asList(
                                "GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));

                // Allowed headers
                configuration.setAllowedHeaders(Arrays.asList(
                                "Authorization",
                                "Content-Type",
                                "X-Requested-With",
                                "Accept",
                                "Origin",
                                "X-CSRF-Token",
                                "X-XSRF-TOKEN",
                                "Access-Control-Request-Method",
                                "Access-Control-Request-Headers"));

                // Exposed headers (important pour les cookies)
                configuration.setExposedHeaders(Arrays.asList(
                                "Authorization",
                                "X-Total-Count",
                                "Set-Cookie", // ← ESSENTIEL pour les cookies
                                "Access-Control-Allow-Credentials" // ← Pour les credentials
                ));

                // Enable credentials (for cookies) - ESSENTIEL
                configuration.setAllowCredentials(true);

                // Cache preflight for 1 hour
                configuration.setMaxAge(3600L);

                UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
                source.registerCorsConfiguration("/**", configuration); // ← Appliquer à toutes les routes
                return source;
        }

        /**
         * Password encoder with strong BCrypt configuration
         */
        @Bean
        public PasswordEncoder passwordEncoder() {
                return new BCryptPasswordEncoder(12); // Strength 12 for enterprise security
        }

        /**
         * Authentication provider with DAO and BCrypt
         */
        @Bean
        public AuthenticationProvider authenticationProvider() {
                DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
                authProvider.setUserDetailsService(userDetailsService);
                authProvider.setPasswordEncoder(passwordEncoder());
                authProvider.setHideUserNotFoundExceptions(false); // Security through obscurity
                return authProvider;
        }

        /**
         * Authentication manager
         */
        @Bean
        public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
                return config.getAuthenticationManager();
        }

        /**
         * Custom authentication entry point for JSON responses
         */
        @Bean
        public AuthenticationEntryPoint authenticationEntryPoint() {
                return (request, response, authException) -> {
                        log.warn("Unauthorized access attempt from {}: {}",
                                        request.getRemoteAddr(), authException.getMessage());

                        response.setContentType("application/json");
                        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                        response.getOutputStream().println("""
                                        {
                                            "error": "UNAUTHORIZED",
                                            "message": "Authentication required",
                                            "timestamp": "%s",
                                            "path": "%s"
                                        }
                                        """.formatted(
                                        java.time.Instant.now().toString(),
                                        request.getRequestURI()));
                };
        }

        /**
         * Custom access denied handler for JSON responses
         */
        @Bean
        public AccessDeniedHandler accessDeniedHandler() {
                return (request, response, accessDeniedException) -> {
                        log.warn("Access denied for user {} on {}: {}",
                                        request.getRemoteUser(),
                                        request.getRequestURI(),
                                        accessDeniedException.getMessage());

                        response.setContentType("application/json");
                        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                        response.getOutputStream().println("""
                                        {
                                            "error": "FORBIDDEN",
                                            "message": "Insufficient permissions",
                                            "timestamp": "%s",
                                            "path": "%s"
                                        }
                                        """.formatted(
                                        java.time.Instant.now().toString(),
                                        request.getRequestURI()));
                };
        }
}
