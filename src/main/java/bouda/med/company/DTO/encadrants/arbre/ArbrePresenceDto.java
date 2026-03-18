package bouda.med.company.DTO.encadrants.arbre;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ArbrePresenceDto {
    private String projectId;
    private String projectName;
    private List<ModuleArbreDto> modules;
}
