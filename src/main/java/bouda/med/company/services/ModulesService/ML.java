package bouda.med.company.services.ModulesService;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import bouda.med.company.DTO.ModulesDTO.ModulesDto;
import bouda.med.company.DTO.ModulesDTO.ModulesReDto;
import bouda.med.company.models.Modules;

@Service
public class ML implements ModulesService {

    @Override
    public ModulesDto createModules(ModulesDto Dto) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'createModules'");
    }

    @Override
    public ModulesDto updateModules(String id, ModulesDto Dto) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'updateModules'");
    }

    @Override
    public void deleteModules(String id) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'deleteModules'");
    }

    @Override
    public ModulesDto getModulesById(String id) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getModulesById'");
    }

    @Override
    public List<ModulesReDto> getAllModuless() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getAllModuless'");
    }

    @Override
    public List<ModulesReDto> getModulessByProjectId(String projectId) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getModulessByProjectId'");
    }

    @Override
    public List<ModulesReDto> getModulessByUserId(String userId) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getModulessByUserId'");
    }

    @Override
    public Map<String, String> getModuleIdAndNamesByProjectId(String projectId) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getModuleIdAndNamesByProjectId'");
    }

    @Override
    public Modules convertToEntity(ModulesDto dto) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'convertToEntity'");
    }

    @Override
    public ModulesDto convertToDto(Modules modules) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'convertToDto'");
    }

    @Override
    public ModulesReDto convertToReDto(Modules modules) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'convertToReDto'");
    }

}
