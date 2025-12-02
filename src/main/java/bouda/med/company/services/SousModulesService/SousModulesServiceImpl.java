package bouda.med.company.services.SousModulesService;

import bouda.med.company.dao.SousModulesDao;
import bouda.med.company.exception.UnauthorizedOperationException;
import bouda.med.company.DTO.SousModules.SousModulesRequestDto;
import bouda.med.company.DTO.SousModules.SousModulesResponseDto;
import bouda.med.company.dao.ModulesDao;
import bouda.med.company.models.SousModules;
import bouda.med.company.models.Modules;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SousModulesServiceImpl implements SousModulesService {

    private final SousModulesDao sousModulesDao;
    private final ModulesDao modulesDao;

    @Override
    public SousModulesResponseDto createSousModules(SousModulesRequestDto request) {
        Modules module = modulesDao.findById(request.getModule())
                .orElseThrow(() -> new RuntimeException("Module not found"));

        SousModules existingSousModules = null ;
        if(module.getSousModules() != null){
            if(module.getSousModules().size() > 1 ) {
            if(module.getSousModules().get(0).getName().equals(module.getName()) && module.getSousModules().get(0).getChapitres().size() > 0){
                throw new UnauthorizedOperationException("le module ne peut pas avoir plus d'un sous-module");
            }

            existingSousModules = module.getSousModules().get(0);
            sousModulesDao.delete(existingSousModules);
        }
        }
        

        
        SousModules sousModules = SousModules.builder()
                .name(request.getName())
                .description(request.getDescription())
                .start_date(request.getStart_date())
                .end_date(request.getEnd_date())
                .active(request.getActive())
                .module(module)
                .build();
        
        SousModules savedSousModules = sousModulesDao.save(sousModules);
       
        return convertToResponseDto(savedSousModules);
    }

    @Override
    public SousModulesResponseDto updateSousModules(String id, SousModulesRequestDto request) {
        SousModules existingSousModules = sousModulesDao.findById(id)
                .orElseThrow(() -> new RuntimeException("SousModules not found"));
        
        updateSousModulesFromRequest(request, existingSousModules);
        SousModules updatedSousModules = sousModulesDao.save(existingSousModules);
        return convertToResponseDto(updatedSousModules);
    }

    @Override
    public void deleteSousModules(String id) {
        sousModulesDao.deleteById(id);
    }

    @Override
    public SousModulesResponseDto getSousModulesById(String id) {
        SousModules sousModules = sousModulesDao.findById(id)
                .orElseThrow(() -> new RuntimeException("SousModules not found"));
        return convertToResponseDto(sousModules);
    }

    @Override
    public List<SousModulesResponseDto> getAllSousModuless() {
        return sousModulesDao.findAll().stream()
                .map(this::convertToResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<SousModulesResponseDto> getSousModulessByModule(String moduleId) {
        return sousModulesDao.findByModuleId(moduleId).stream()
                .map(this::convertToResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<SousModulesResponseDto> getActiveSousModuless(Boolean active) {
        return sousModulesDao.findByActive(active).stream()
                .map(this::convertToResponseDto)
                .collect(Collectors.toList());
    }

    private SousModulesResponseDto convertToResponseDto(SousModules sousModules) {
        return SousModulesResponseDto.builder()
                .id(sousModules.getId())
                .name(sousModules.getName())
                .description(sousModules.getDescription())
                .start_date(sousModules.getStart_date())
                .end_date(sousModules.getEnd_date())
                .active(sousModules.getActive())
                .build();
    }

    private void updateSousModulesFromRequest(SousModulesRequestDto request, SousModules sousModules) {
        if (request.getName() != null) {
            sousModules.setName(request.getName());
        }
        if (request.getDescription() != null) {
            sousModules.setDescription(request.getDescription());
        }
        if (request.getStart_date() != null) {
            sousModules.setStart_date(request.getStart_date());
        }
        if (request.getEnd_date() != null) {
            sousModules.setEnd_date(request.getEnd_date());
        }
        if (request.getActive() != null) {
            sousModules.setActive(request.getActive());
        }
        if (request.getModule() != null) {
            Modules module = modulesDao.findById(request.getModule())
                    .orElseThrow(() -> new RuntimeException("Module not found"));
            sousModules.setModule(module);
        }
    }
}