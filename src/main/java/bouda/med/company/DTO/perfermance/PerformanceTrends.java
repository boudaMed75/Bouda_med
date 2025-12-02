package bouda.med.company.DTO.perfermance;


import java.time.LocalDate;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PerformanceTrends {
    private String userId;
    private int tachesCetteSemaine;
    private Map<LocalDate, Long> tachesParJour;
    private boolean objectifAtteint;
    private WeeklyComparison comparaisonSemainePrecedente;
}
