package bouda.med.company.encadrantsServices.planing.seancesuivi.dto;

import bouda.med.company.models.Seance;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateSuiviSeanceDto {

    private Integer numeroSemaine;

    private Date dateReelle;

    @NotNull(message = "Le statut réel est obligatoire")
    private Seance.StatusSeance statusReel;

    private String motifAnnulationOuReport;

    @NotBlank(message = "L'identifiant de la séance planifiée est obligatoire")
    private String seancePlanifieeId;

    private String seanceDeRemplacementId;
}
