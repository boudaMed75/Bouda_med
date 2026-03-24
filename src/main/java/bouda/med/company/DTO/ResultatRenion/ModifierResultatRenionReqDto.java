package bouda.med.company.DTO.ResultatRenion;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ModifierResultatRenionReqDto {
    private String title;
    private String description;
    private Date dateStart;
    private Date dateEnd;
    private String demandeId;
}
