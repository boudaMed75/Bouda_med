package bouda.med.company.services.auth;

import lombok.Builder;
import lombok.Data;

/**
 * Token validation response DTO
 */
@Data
@Builder
public class TokenValidationResponse {
    private boolean valid;
    private String userId;
    private String email;
    private String role;
    private String error;
    private String errorMessage;
}