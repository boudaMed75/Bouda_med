package bouda.med.company.DTO.dashboard;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DashboardContentSummaryDto {
    private String id;
    private String title;
    private ContentType type;

    public enum ContentType {
        CHAPITRE,
        TD,
        TP
    }
}
