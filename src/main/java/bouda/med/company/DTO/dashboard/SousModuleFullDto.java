package bouda.med.company.DTO.dashboard;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SousModuleFullDto {
    private String id;
    private String name;
    private String description;
    private Boolean active;

    private List<DashboardContentSummaryDto> chapitres;
    private List<DashboardContentSummaryDto> travauxDiriges;
    private List<DashboardContentSummaryDto> travauxPratiques;
}
