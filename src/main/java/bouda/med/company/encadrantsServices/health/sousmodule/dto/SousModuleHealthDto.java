package bouda.med.company.encadrantsServices.health.sousmodule.dto;

import java.time.LocalDateTime;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SousModuleHealthDto {
    private String sousModuleId;
    private String sousModuleName;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private boolean isHealthy; // True si on a un chapitre dans CHACUNE des périodes de 14 jours écoulées
    private List<PeriodHealthDto> periods;
}
