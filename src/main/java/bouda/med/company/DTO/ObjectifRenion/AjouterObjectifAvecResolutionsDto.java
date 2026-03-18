package bouda.med.company.DTO.ObjectifRenion;

import bouda.med.company.DTO.ResolutionRenion.AjouterResolutionReqDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AjouterObjectifAvecResolutionsDto {
    private String titre;
    private String description;
    private String renionId; // ID of the associated Renion
    private List<AjouterResolutionReqDto> resolutions; // The associated resolutions
}
