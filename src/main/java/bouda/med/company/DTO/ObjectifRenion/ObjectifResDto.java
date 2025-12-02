package bouda.med.company.DTO.ObjectifRenion;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ObjectifResDto {
    private String id;
    private String titre;
    private String description;
    private String renionId;
    private List<String> resolutionIds; // List of associated resolution IDs
}