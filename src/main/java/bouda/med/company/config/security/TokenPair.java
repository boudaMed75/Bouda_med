package bouda.med.company.config.security;

import lombok.Builder;
import lombok.Data;

/**
 * Token pair containing access and refresh tokens
 */
@Data
@Builder
public class TokenPair {
    private JwtTokenInfo accessToken;
    private JwtTokenInfo refreshToken;
}