package bouda.med.company.services.auth;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Logout request DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LogoutRequest {
    private String refreshToken;
    
    // Flag to logout from all devices
    @Builder.Default
    private boolean logoutFromAllDevices = false;
}