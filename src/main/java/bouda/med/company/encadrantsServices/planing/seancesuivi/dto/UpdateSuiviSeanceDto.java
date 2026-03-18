package bouda.med.company.encadrantsServices.planing.seancesuivi.dto;

import bouda.med.company.models.Seance;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateSuiviSeanceDto {

    private Integer numeroSemaine;

    private Date dateReelle;

    private Seance.StatusSeance statusReel;

    private String motifAnnulationOuReport;

    private String seanceDeRemplacementId;
}
