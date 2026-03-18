package bouda.med.company.DTO.travauxPratiques;

import bouda.med.company.DTO.exercice.ExerciceResDto;
import bouda.med.company.DTO.chapitre.ChapitreSummaryDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TravauxPratiquesEncadrantDto {
    private String id;
    private String titre;
    private String description;
    private String objectifs;
    private String preRequis;
    private String indications;
    private String pointsAbordes;
    private String sousModuleId;
    private String fileUrl;
    private List<ChapitreSummaryDto> chapitresCouverts;
    private List<ExerciceResDto> exercices;
}
