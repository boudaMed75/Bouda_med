package bouda.med.company.DTO.ResultatRenion;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ModifierResultatRenionReqDto {
    private String title;
    private String description;
    private LocalDate dateStart;
    private LocalDate dateEnd;
    private String demandeId;
}
