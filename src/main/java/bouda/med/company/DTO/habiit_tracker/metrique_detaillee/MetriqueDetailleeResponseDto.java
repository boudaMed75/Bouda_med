package bouda.med.company.dto.habiit_tracker.metrique_detaillee;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MetriqueDetailleeResponseDto {

    private Long id;
    private String cle;
    private Double valeur;
    private String unite;
    private Long suiviQuotidienId;
}
