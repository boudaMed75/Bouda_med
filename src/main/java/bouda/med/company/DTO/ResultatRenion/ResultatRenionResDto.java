package bouda.med.company.DTO.ResultatRenion;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

import bouda.med.company.models.ResultatRenion;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ResultatRenionResDto {
    private String id;
    private String title;
    private String description;
    private LocalDate dateStart;
    private LocalDate dateEnd;
    private ResultatRenion.StatutResultat statut;
    private Integer pourcentageAvancement;
    private String demandeId;
    private String demandeTitre;
    private List<String> mecanismSuivreIds;
}
