package bouda.med.company.DTO.exercice;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AjouterExerciceDto {

    private int ordre;
    private String titre;
    private String enonce;
    private Double points;
    private String travauxDirigesId;
    private String travauxPratiquesId;
}
