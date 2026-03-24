package bouda.med.company.DTO.ResultatRenion;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Date;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ResultatRenionResDto {
    private String id;
    private String title;
    private String description;
    private Date dateStart;
    private Date dateEnd;
    private String demandeId;
    private String demandeTitre;
    private List<String> mecanismSuivreIds;
}
