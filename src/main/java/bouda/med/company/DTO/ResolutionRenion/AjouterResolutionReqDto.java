package bouda.med.company.DTO.ResolutionRenion;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AjouterResolutionReqDto {
    private String title;
    private String description;
    private String objectifId; // ID of the associated Objectif
}