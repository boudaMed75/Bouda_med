package bouda.med.company.DTO.encadrantModule;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class EncadrantSimpleDto {
    private String id;
    private String nom;
    private String prenom;
    private String email;
}
