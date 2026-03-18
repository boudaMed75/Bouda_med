package bouda.med.company.dto.habiit_tracker.planification;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlanificationResponseDto {

    private Long id;
    private LocalTime heureRappel;
    private LocalTime heureCible;
    private Boolean estQuotidien;
    private String joursActifs;
    private Long habitudeId;
}
