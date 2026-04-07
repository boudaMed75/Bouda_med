package bouda.med.company.managerServices.module;

import bouda.med.company.DTO.ModulesDTO.ModulesDto;
import bouda.med.company.DTO.encadrantModule.ModuleWithEncadrantDto;

import java.util.List;
import java.util.Map;

public interface PMModuleService {
    ModuleWithEncadrantDto createModules(ModulesDto dto);
    ModuleWithEncadrantDto updateModules(String id, ModulesDto dto);
    void deleteModules(String id);
    ModuleWithEncadrantDto getModulesById(String id);
    List<ModuleWithEncadrantDto> getModulessByProjectId(String projectId);
    List<ModuleWithEncadrantDto> getModulessByUserId(String userId);
    Map<String, String> getModuleIdAndNamesByProjectId(String projectId);
    List<ModuleWithEncadrantDto> getModulesByParentId(String parentId);
    List<ModuleWithEncadrantDto> getModulesByDomaineId(String domaineId);
}
