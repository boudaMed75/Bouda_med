package bouda.med.company.DTO.tache;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AjouterTacheDto {
    private String name;
    private int tacheOrder;
    private String description;
    private Boolean completed;
    private String chapitreId;
    private bouda.med.company.models.enums.StepType stepType;
}