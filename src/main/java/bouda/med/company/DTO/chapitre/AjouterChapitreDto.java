package bouda.med.company.DTO.chapitre;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder

public class AjouterChapitreDto {

    private String name;
    private String description;
    private String chapitreContent;
    private int order;
    private String sous_mo;
    private bouda.med.company.models.enums.StepType stepType;

}
