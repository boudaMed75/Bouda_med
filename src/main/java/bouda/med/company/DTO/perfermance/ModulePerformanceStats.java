package bouda.med.company.DTO.perfermance;

import java.util.List;
import java.util.Map;

import bouda.med.company.DTO.tache.TachesResDto;
import bouda.med.company.models.Taches;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder

public class ModulePerformanceStats {
    private String moduleId;
    private int totalTaches;
    private int tachesCompletees;
    private double tauxCompletion;
    private Map<String, Double> avancementParModule;
    private Map<String, Double> avancementParSousModule;
    private List<TachesResDto> dernieresTachesCompletees;
}
