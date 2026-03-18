package bouda.med.company.encadrantsServices.planing.seancesuivi.dto;

import bouda.med.company.models.Seance;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SuiviSeanceResponseDto {

    private String id;
    
    private Integer numeroSemaine;

    private Date dateReelle;

    private Seance.StatusSeance statusReel;

    private String motifAnnulationOuReport;

    private String seancePlanifieeId;

    private String seanceDeRemplacementId;

    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
}
