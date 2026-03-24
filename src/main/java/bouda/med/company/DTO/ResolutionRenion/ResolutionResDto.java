package bouda.med.company.DTO.ResolutionRenion;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ResolutionResDto {
    private String id;
    private String title;
    private String description;
    private String objectifId;
}