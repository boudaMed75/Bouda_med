// package bouda.med.company.config;

// import org.springframework.context.annotation.Bean;
// import org.springframework.context.annotation.Configuration;
// import org.springframework.security.authentication.AuthenticationProvider;
// import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
// import org.springframework.security.config.annotation.web.builders.HttpSecurity;
// import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
// import org.springframework.security.config.http.SessionCreationPolicy;
// import org.springframework.security.web.SecurityFilterChain;
// import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
// import org.springframework.web.cors.CorsConfiguration;
// import org.springframework.web.cors.CorsConfigurationSource;
// import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

// import lombok.RequiredArgsConstructor;

// import java.util.Arrays;
// import java.util.List;

// /**
//  * LEGACY SECURITY CONFIGURATION - DISABLED
//  * 
//  * This configuration has been replaced by EnterpriseSecurityConfig
//  * which provides enterprise-grade JWT security with:
//  * - RS256 asymmetric encryption
//  * - Token rotation and reuse detection
//  * - Comprehensive security headers
//  * - Enhanced audit logging
//  * 
//  * @deprecated Use EnterpriseSecurityConfig instead
//  */
// // @Configuration - DISABLED: Replaced by EnterpriseSecurityConfig
// // @EnableWebSecurity
// // @EnableMethodSecurity
// @RequiredArgsConstructor

// public class SecurityConfiguration {

//     private static final String[] WHITE_LIST_URL = {
//             "/api/v1/auth/**",
//             "/api/v1/auth/logout",
//             "/api/v1/auth/refresh-token",
//             "/swagger-ui/**",
//             "/v3/api-docs/**",
//             "/actuator/health"
//     };

//     private static final String[] ADMIN_URLS = {
//             "/api/v1/admin/**"
//     };

//     private final JwtAuthenticationFilter jwtAuthFilter;
//     private final AuthenticationProvider authenticationProvider;
//     private final RateLimitFilter rateLimitFilter;
//     private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

//     @Bean
//     public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
//         http
//             .cors(cors -> cors.configurationSource(corsConfigurationSource()))
//             .csrf(csrf -> csrf.disable())
//             .authorizeHttpRequests(req -> req
//                 .requestMatchers(WHITE_LIST_URL).permitAll()
//                 .requestMatchers(ADMIN_URLS).hasRole("ADMIN") // Protection spécifique pour les URLs admin
//                 .requestMatchers("/api/v1/file-management/**").hasAnyRole("ADMIN", "PROJECT_MANAGER", "USER")
//                 .anyRequest().authenticated()
//             )
//             .sessionManagement(session -> session
//                 .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
//             )
//             .authenticationProvider(authenticationProvider)
//             .exceptionHandling(exceptions -> exceptions
//                 .authenticationEntryPoint(jwtAuthenticationEntryPoint)
//             )
//             .addFilterBefore(rateLimitFilter, UsernamePasswordAuthenticationFilter.class)
//             .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
//             .logout(logout -> logout
//                 .logoutUrl("/api/v1/auth/logout")
//                 .permitAll()
//                 .logoutSuccessHandler((request, response, authentication) -> {
//                     response.setStatus(200);
//                     response.getWriter().write("{\"message\":\"Logout successful\"}");
//                     response.setContentType("application/json");
//                 })
//             );

//         return http.build();
//     }

//    @Bean
// CorsConfigurationSource corsConfigurationSource() {
//     CorsConfiguration configuration = new CorsConfiguration();
//     configuration.setAllowedOriginPatterns(List.of("*")); // ← Utiliser patterns au lieu de origins
//     configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
//     configuration.setAllowedHeaders(List.of("*"));
//     configuration.setAllowCredentials(true);
    
//     UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
//     source.registerCorsConfiguration("/**", configuration);
//     return source;
// }
// }