package bouda.med.company.services.auth;

import lombok.Builder;
import lombok.Data;

/**
 * Authentication response DTO
 */
@Data
@Builder
public class AuthenticationResponse {
    private String accessToken;
    private String refreshToken;
    private String tokenType;
    private long expiresIn;
    private UserResponse user;
}