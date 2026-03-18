package bouda.med.company.DTO.encadrantModule;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class EncadrantWithModulesDto {
    private String id;
    private String nom;
    private String prenom;
    private String email;
    private String code;
    private List<ModuleSimpleDto> modules;
}
