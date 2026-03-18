package bouda.med.company.managerServices.sousModuleService;

import java.util.List;

import bouda.med.company.DTO.SousModules.SousModulesRequestDto;
import bouda.med.company.DTO.SousModules.SousModulesResponseDto;

public interface PMSousModulesService {
    SousModulesResponseDto createSousModules(SousModulesRequestDto request);
    SousModulesResponseDto updateSousModules(String id, SousModulesRequestDto request);
    void deleteSousModules(String id);
    SousModulesResponseDto getSousModulesById(String id);
    List<SousModulesResponseDto> getAllSousModuless();
    List<SousModulesResponseDto> getSousModulessByModule(String moduleId);
    List<SousModulesResponseDto> getActiveSousModuless(Boolean active);
}
