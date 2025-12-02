// package bouda.med.company.config;


// import java.io.IOException;

// import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
// import org.springframework.security.core.context.SecurityContextHolder;
// import org.springframework.security.core.userdetails.UserDetails;
// import org.springframework.security.core.userdetails.UserDetailsService;
// import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
// import org.springframework.stereotype.Component;
// import org.springframework.web.filter.OncePerRequestFilter;

// import bouda.med.company.user.TokenDao;
// import io.jsonwebtoken.ExpiredJwtException;
// import io.jsonwebtoken.MalformedJwtException;
// import io.jsonwebtoken.UnsupportedJwtException;
// import io.jsonwebtoken.security.SignatureException;
// import jakarta.servlet.FilterChain;
// import jakarta.servlet.ServletException;
// import jakarta.servlet.http.HttpServletRequest;
// import jakarta.servlet.http.HttpServletResponse;
// import lombok.RequiredArgsConstructor;
// import lombok.extern.slf4j.Slf4j;

// /**
//  * LEGACY JWT AUTHENTICATION FILTER - DISABLED
//  * 
//  * This filter has been replaced by EnterpriseJwtAuthenticationFilter
//  * which provides enhanced security validation.
//  * 
//  * @deprecated Use EnterpriseJwtAuthenticationFilter instead
//  */
// // @Component - DISABLED: Replaced by EnterpriseJwtAuthenticationFilter
// @RequiredArgsConstructor
// @Slf4j
// public class JwtAuthenticationFilter extends OncePerRequestFilter {

//     private final JwtService jwtService;
//     private final UserDetailsService userDetailsService;
//     private final TokenDao tokenDao;

//     @Override
//     protected void doFilterInternal(
//             HttpServletRequest request,
//             HttpServletResponse response,
//             FilterChain filterChain
//     ) throws ServletException, IOException {
        
//         try {
//             // Bypass pour les endpoints d'authentification
//             if (request.getServletPath().contains("/api/v1/auth")) {
//                 filterChain.doFilter(request, response);
//                 return;
//             }

//             final String authHeader = request.getHeader("Authorization");
            
//             // Si pas de header Authorization ou pas de Bearer token
//             if (authHeader == null || !authHeader.startsWith("Bearer ")) {
//                 filterChain.doFilter(request, response);
//                 return;
//             }

//             final String jwt = authHeader.substring(7);
//             final String userEmail;
            
//             try {
//                 userEmail = jwtService.extractUsername(jwt);
//             } catch (ExpiredJwtException e) {
//                 log.warn("JWT token is expired for request: {}", request.getRequestURI());
//                 filterChain.doFilter(request, response);
//                 return;
//             } catch (MalformedJwtException e) {
//                 log.warn("JWT token is malformed for request: {}", request.getRequestURI());
//                 filterChain.doFilter(request, response);
//                 return;
//             } catch (SignatureException e) {
//                 log.warn("JWT signature is invalid for request: {}", request.getRequestURI());
//                 filterChain.doFilter(request, response);
//                 return;
//             } catch (UnsupportedJwtException e) {
//                 log.warn("JWT token is unsupported for request: {}", request.getRequestURI());
//                 filterChain.doFilter(request, response);
//                 return;
//             } catch (IllegalArgumentException e) {
//                 log.warn("JWT claims string is empty for request: {}", request.getRequestURI());
//                 filterChain.doFilter(request, response);
//                 return;
//             }

//             if (userEmail != null && SecurityContextHolder.getContext().getAuthentication() == null) {
//                 try {
//                     UserDetails userDetails = this.userDetailsService.loadUserByUsername(userEmail);
                    
//                     // Extract JTI from JWT for proper token lookup
//                     String jti = jwtService.extractClaim(jwt, claims -> claims.getId());
//                     boolean isTokenValid = jti != null && tokenDao.findByJti(jti)
//                             .map(t -> !t.getExpired() && !t.getRevoked())
//                             .orElse(false);
                    
//                     if (jwtService.isTokenValid(jwt, userDetails) && isTokenValid) {
//                         UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
//                                 userDetails,
//                                 null,
//                                 userDetails.getAuthorities()
//                         );
                        
//                         authToken.setDetails(
//                                 new WebAuthenticationDetailsSource().buildDetails(request)
//                         );
                        
//                         SecurityContextHolder.getContext().setAuthentication(authToken);
//                         log.debug("Successfully authenticated user: {} for request: {}", userEmail, request.getRequestURI());
//                     } else {
//                         log.warn("Invalid or revoked token for user: {} and request: {}", userEmail, request.getRequestURI());
//                     }
//                 } catch (Exception e) {
//                     log.error("Error loading user details for email: {} and request: {}", userEmail, request.getRequestURI(), e);
//                 }
//             }
            
//         } catch (Exception e) {
//             log.error("Unexpected error in JWT authentication filter for request: {}", request.getRequestURI(), e);
//         }
        
//         filterChain.doFilter(request, response);
//     }
// }
