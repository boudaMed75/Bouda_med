package bouda.med.company.encadrantsServices.health.sousmodule.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PeriodHealthDto {
    private int periodNumber;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private boolean hasChapter;
}
