package bouda.med.company.services.auth;



import org.springframework.stereotype.Service;

import bouda.med.company.config.JwtService;
import bouda.med.company.token.Token;
import bouda.med.company.token.TokenType;
import bouda.med.company.user.TokenDao;
import bouda.med.company.user.User;
import lombok.RequiredArgsConstructor;

import java.util.Date;
import java.util.List;
import java.util.UUID;



@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private final TokenDao tokenRepository;
    private final JwtService jwtService;

    public String createRefreshToken(User user) {
        // Invalider les anciens tokens
        revokeAllUserTokens(user);
        
        // Créer un nouveau token
        String refreshToken = UUID.randomUUID().toString();
        
        // Sauvegarder en base de données
        Token token = Token.builder()
                .token(refreshToken)
                .tokenType(TokenType.BEARER)
                .expired(false)
                .revoked(false)
                .user(user)
                .expirationDate(calculateExpirationDate(jwtService.getRefreshExpirationInSeconds()))
                .build();
        
        tokenRepository.save(token);
        
        return refreshToken;
    }

    private Date calculateExpirationDate(long expirationInSeconds) {
        return new Date(System.currentTimeMillis() + expirationInSeconds * 1000);
    }

    public void revokeAllUserTokens(User user) {
        List<Token> validTokens = tokenRepository.findAllValidTokenByUser(user.getId());
        if (validTokens.isEmpty()) {
            return;
        }
        
        validTokens.forEach(token -> {
            token.setExpired(true);
            token.setRevoked(true);
        });
        
        tokenRepository.saveAll(validTokens);
    }

    public boolean isRefreshTokenValid(String token) {
        return tokenRepository.findByToken(token)
                .map(t -> !t.isExpired() && !t.isRevoked() && 
                     !t.getExpirationDate().before(new Date()))
                .orElse(false);
    }

    public String getUsernameFromRefreshToken(String refreshToken) {
        return tokenRepository.findByToken(refreshToken)
                .map(t -> t.getUser().getUsername())
                .orElseThrow(() -> new RuntimeException("Refresh token non trouvé"));
    }
}