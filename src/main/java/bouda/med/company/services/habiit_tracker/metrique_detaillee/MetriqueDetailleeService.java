package bouda.med.company.services.habiit_tracker.metrique_detaillee;

import bouda.med.company.dto.habiit_tracker.metrique_detaillee.MetriqueDetailleeRequestDto;
import bouda.med.company.dto.habiit_tracker.metrique_detaillee.MetriqueDetailleeResponseDto;

import java.util.List;

public interface MetriqueDetailleeService {
    MetriqueDetailleeResponseDto createMetriqueDetaillee(MetriqueDetailleeRequestDto request);

    MetriqueDetailleeResponseDto updateMetriqueDetaillee(Long id, MetriqueDetailleeRequestDto request);

    void deleteMetriqueDetaillee(Long id);

    MetriqueDetailleeResponseDto getMetriqueDetailleeById(Long id);

    List<MetriqueDetailleeResponseDto> getAllMetriquesDetaillees();

    List<MetriqueDetailleeResponseDto> getMetriquesDetailleesBySuiviQuotidienId(Long suiviQuotidienId);
}
