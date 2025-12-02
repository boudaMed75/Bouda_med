package bouda.med.company.DTO.perfermance;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder

public class UserPerformanceStats {
    private String userId;
    private int totalTachesCompletees;
    private double moyenneQuotidienne;
    private Map<LocalDate, Long> tachesParJour;
    private Map<String, Long> tachesParChapitre;
    private Map<String, Long> tachesParSousModule;
    private LocalDateTime periodeDebut;
    private LocalDateTime periodeFin;
}
