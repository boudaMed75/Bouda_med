// package bouda.med.company.config;

// import lombok.RequiredArgsConstructor;
// import org.springframework.messaging.Message;
// import org.springframework.messaging.MessageChannel;
// import org.springframework.messaging.simp.stomp.StompCommand;
// import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
// import org.springframework.messaging.support.ChannelInterceptor;
// import org.springframework.messaging.support.MessageHeaderAccessor;
// import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
// import org.springframework.security.core.context.SecurityContextHolder;
// import org.springframework.security.core.userdetails.UserDetails;
// import org.springframework.security.core.userdetails.UserDetailsService;
// import org.springframework.stereotype.Component;

// import bouda.med.company.user.TokenDao;

// import java.util.List;

// /**
//  * LEGACY AUTH CHANNEL INTERCEPTOR - RE-ENABLED FOR WEBSOCKET COMPATIBILITY
//  * 
//  * This interceptor has been temporarily re-enabled to support WebSocket authentication
//  * until enterprise WebSocket security is implemented.
//  * 
//  * @deprecated Consider implementing enterprise WebSocket security
//  */
// @Component
// @RequiredArgsConstructor
// public class AuthChannelInterceptor implements ChannelInterceptor {

//     private final JwtService jwtService;
//     private final UserDetailsService userDetailsService;
//     private final TokenDao tokenDao;

//     @Override
//     public Message<?> preSend(Message<?> message, MessageChannel channel) {
//         StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        
//         if (accessor != null && StompCommand.CONNECT.equals(accessor.getCommand())) {
//             List<String> authorization = accessor.getNativeHeader("Authorization");
            
//             if (authorization != null && !authorization.isEmpty()) {
//                 String authHeader = authorization.get(0);
                
//                 if (authHeader.startsWith("Bearer ")) {
//                     String jwt = authHeader.substring(7);
                    
//                     try {
//                         String userEmail = jwtService.extractUsername(jwt);
                        
//                         if (userEmail != null) {
//                             UserDetails userDetails = this.userDetailsService.loadUserByUsername(userEmail);
                            
//                             // Extract JTI from JWT for proper token lookup
//                             String jti = jwtService.extractClaim(jwt, claims -> claims.getId());
//                             boolean isTokenValid = jti != null && tokenDao.findByJti(jti)
//                                     .map(t -> !t.getExpired() && !t.getRevoked())
//                                     .orElse(false);
                            
//                             if (jwtService.isTokenValid(jwt, userDetails) && isTokenValid) {
//                                 UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
//                                         userDetails, null, userDetails.getAuthorities());
//                                 SecurityContextHolder.getContext().setAuthentication(auth);
//                                 accessor.setUser(auth);
//                             }
//                         }
//                     } catch (Exception e) {
//                         // Gérer l'erreur d'authentification
//                     }
//                 }
//             }
//         }
//         return message;
//     }
// }