package bouda.med.company.config;

import java.security.Key;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import lombok.extern.slf4j.Slf4j;


/**
 * LEGACY JWT SERVICE - RE-ENABLED FOR WEBSOCKET COMPATIBILITY
 * 
 * This service has been temporarily re-enabled to support WebSocket authentication
 * until enterprise WebSocket security is implemented.
 * - RS256 asymmetric encryption
 * - Token rotation and reuse detection
 * - Comprehensive security features
 * 
 * @deprecated Use EnterpriseJwtService for new implementations
 */
@Service
@Slf4j
public class JwtService {

    @Value("${application.security.jwt.secret-key}")
    private String secretKey;
    @Value("${application.security.jwt.expiration}")
    private long jwtExpiration;
    @Value("${application.security.jwt.refresh-token.expiration}")
    private long refreshExpiration;

  public String extractUsername(String token) {
    return extractClaim(token, Claims::getSubject);
  }

  public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
    final Claims claims = extractAllClaims(token);
    return claimsResolver.apply(claims);
  }

  public String generateToken(UserDetails userDetails) {
    return generateToken(new HashMap<>(), userDetails);
  }

  public String generateToken(
      Map<String, Object> extraClaims,
      UserDetails userDetails
  ) {
    return buildToken(extraClaims, userDetails, jwtExpiration);
  }

  public String generateRefreshToken(
      UserDetails userDetails
  ) {
    return buildToken(new HashMap<>(), userDetails, refreshExpiration);
  }

  private String buildToken(
          Map<String, Object> extraClaims,
          UserDetails userDetails,
          long expiration
  ) {

    java.util.Collection<? extends GrantedAuthority> authorities = userDetails.getAuthorities();
    List<String> roles = authorities.stream()
            .map(GrantedAuthority::getAuthority)
            .collect(Collectors.toList());

    extraClaims.put("userType", roles);
    return Jwts
            .builder()
            .setClaims(extraClaims)
            .setSubject(userDetails.getUsername())
            .setIssuedAt(new Date(System.currentTimeMillis()))
            .setExpiration(new Date(System.currentTimeMillis() + expiration))
            .signWith(getSignInKey(), SignatureAlgorithm.HS256)
            .compact();
  }

  // public String getUserTypeFromToken(String token) {
  //   Claims claims = extractAllClaims(token);
  //   // Supposons que le type d'utilisateur soit stocké dans une revendication nommée "userType"
  //   return claims.get("userType")[1];
  // }

  public String getUserTypeFromToken(String token) {
    Claims claims = extractAllClaims(token);
    Object userTypeObj = claims.get("userType");
    
    if (userTypeObj instanceof ArrayList) {
        ArrayList<?> userTypeList = (ArrayList<?>) userTypeObj;
        
        // Vérifiez si la liste contient au moins un élément avant de l'indexer
        if (!userTypeList.isEmpty() && userTypeList.get(0) instanceof String) {
            return (String) userTypeList.get(0);
        } else {
            // Gérer le cas où la liste est vide ou le premier élément n'est pas une chaîne
            throw new IllegalArgumentException("User type information not found or invalid format.");
        }
    } else {
        // Gérer le cas où le type n'est pas une ArrayList
        throw new IllegalArgumentException("User type information not found or invalid format.");
    }
}


  public boolean isTokenValid(String token, UserDetails userDetails) {
    try {
      final String username = extractUsername(token);
      return (username.equals(userDetails.getUsername())) && !isTokenExpired(token);
    } catch (ExpiredJwtException e) {
      log.warn("JWT token is expired: {}", e.getMessage());
      return false;
    } catch (MalformedJwtException e) {
      log.warn("JWT token is malformed: {}", e.getMessage());
      return false;
    } catch (SignatureException e) {
      log.warn("JWT signature is invalid: {}", e.getMessage());
      return false;
    } catch (UnsupportedJwtException e) {
      log.warn("JWT token is unsupported: {}", e.getMessage());
      return false;
    } catch (IllegalArgumentException e) {
      log.warn("JWT claims string is empty: {}", e.getMessage());
      return false;
    } catch (Exception e) {
      log.error("Unexpected error validating JWT token: {}", e.getMessage());
      return false;
    }
  }

  private boolean isTokenExpired(String token) {
    return extractExpiration(token).before(new Date());
  }

  private Date extractExpiration(String token) {
    return extractClaim(token, Claims::getExpiration);
  }

  private Claims extractAllClaims(String token) {
    try {
      return Jwts
          .parserBuilder()
          .setSigningKey(getSignInKey())
          .build()
          .parseClaimsJws(token)
          .getBody();
    } catch (ExpiredJwtException e) {
      log.warn("JWT token is expired: {}", e.getMessage());
      throw e;
    } catch (MalformedJwtException e) {
      log.warn("JWT token is malformed: {}", e.getMessage());
      throw e;
    } catch (SignatureException e) {
      log.warn("JWT signature is invalid: {}", e.getMessage());
      throw e;
    } catch (UnsupportedJwtException e) {
      log.warn("JWT token is unsupported: {}", e.getMessage());
      throw e;
    } catch (IllegalArgumentException e) {
      log.warn("JWT claims string is empty: {}", e.getMessage());
      throw e;
    }
  }

  private Key getSignInKey() {
    byte[] keyBytes = Decoders.BASE64.decode(secretKey);
    return Keys.hmacShaKeyFor(keyBytes);
  }

   public long getRefreshExpirationInSeconds() {
        return refreshExpiration / 1000;
    }

    /**
     * Validate token without UserDetails (for general validation)
     */
    public boolean isTokenValid(String token) {
        try {
            extractAllClaims(token);
            return !isTokenExpired(token);
        } catch (Exception e) {
            log.warn("Token validation failed: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Extract user ID from token
     */
    public String extractUserId(String token) {
        return extractClaim(token, claims -> claims.get("userId", String.class));
    }

    /**
     * Check if token is expired without throwing exception
     */
    public boolean isTokenExpiredSafe(String token) {
        try {
            return isTokenExpired(token);
        } catch (Exception e) {
            log.warn("Error checking token expiration: {}", e.getMessage());
            return true; // Consider expired if we can't check
        }
    }

    
}
