package bouda.med.company.DTO.ObjectifRenion;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AjouterObjectifReqDto {
    private String titre;
    private String description;
    private String renionId; // ID of the associated Renion
} 
