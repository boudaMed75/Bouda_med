package bouda.med.company.DTO.encadrants;


import bouda.med.company.user.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class EncadrantResponseDTO {
    
    private String id;
    private String nom;
    private String prenom;
    private String email;
    private String code;
    private Boolean is_active;
    private Role role;
    
}