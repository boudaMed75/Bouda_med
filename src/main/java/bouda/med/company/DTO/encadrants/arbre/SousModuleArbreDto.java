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
public class SousModuleArbreDto {
    private String id;
    private String name;
    private List<EntityRefDto> chapitres;
    private List<EntityRefDto> travauxDiriges;
    private List<EntityRefDto> travauxPratiques;
}
