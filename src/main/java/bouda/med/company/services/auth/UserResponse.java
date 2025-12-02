package bouda.med.company.services.auth;

import bouda.med.company.user.User;
import lombok.Builder;
import lombok.Data;

/**
 * User response DTO (safe user info without sensitive data)
 */
@Data
@Builder
public class UserResponse {
    private String id;
    private String email;
    private String nom;
    private String prenom;
    private String code;
    private String role;
    private boolean isActive;
    private String profilImg;

    public static UserResponse fromUser(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .nom(user.getNom())
                .prenom(user.getPrenom())
                .code(user.getCode())
                .role(user.getRole() != null ? user.getRole().name() : null)
                .isActive(user.getIs_active() != null ? user.getIs_active() : false)
                .profilImg(user.getProfil_img())
                .build();
    }
}