package bouda.med.company.services.ModulesService;

import bouda.med.company.DTO.ModulesDTO.ModulesDto;
import bouda.med.company.DTO.ModulesDTO.ModulesReDto;
import bouda.med.company.models.Modules;

import java.util.List;
import java.util.Map;

public interface ModulesService {
    ModulesDto createModules(ModulesDto Dto);
    ModulesDto updateModules(String id, ModulesDto Dto);
    void deleteModules(String id);
    ModulesDto getModulesById(String id);
    List<ModulesReDto> getAllModuless();
    List<ModulesReDto> getModulessByProjectId(String projectId);
    List<ModulesReDto> getModulessByUserId(String userId);
    Map<String, String> getModuleIdAndNamesByProjectId(String projectId);

    Modules convertToEntity(ModulesDto dto);
    ModulesDto convertToDto(Modules modules) ;
    ModulesReDto convertToReDto(Modules modules);
}
