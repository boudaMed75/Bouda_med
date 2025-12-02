package bouda.med.company.DTO.chapitre;

import java.util.List;

import bouda.med.company.DTO.tache.AjouterTacheDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AjouterChapitreAvecTachesDto {
    private String name;
    private String description;
    private String sousModuleId;
    private List<AjouterTacheDto> taches;
}