package bouda.med.company.DTO.travauxPratiques;

import bouda.med.company.DTO.exercice.AjouterExerciceDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AjouterTravauxPratiquesDto {
    private String titre;
    private String description;
    private String objectifs;
    private String preRequis;
    private String indications;
    private String pointsAbordes;
    private String sousModuleId;
    private List<AjouterExerciceDto> exercices;
}
