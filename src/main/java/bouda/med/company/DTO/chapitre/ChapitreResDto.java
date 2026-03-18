package bouda.med.company.DTO.chapitre;

import java.util.List;
import bouda.med.company.DTO.tache.TachesResDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ChapitreResDto {
    private String id;
    private String name;
    private String description;
    private String chapitreContent;
    private int order;
    private List<TachesResDto> taches;
    private String sousModuleId; // Ajouté pour référence
    private bouda.med.company.models.enums.StepType stepType;
}