package bouda.med.company.DTO.dashboard;

import bouda.med.company.DTO.projet.ProjetResponseDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class EncadrantDashboardDto {
    private ProjetResponseDto project;
    private List<ModuleFullDto> modules;
}
