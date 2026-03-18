package bouda.med.company.managerServices.sousModuleService;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import bouda.med.company.DTO.SousModules.SousModulesRequestDto;
import bouda.med.company.DTO.SousModules.SousModulesResponseDto;
import bouda.med.company.dao.ModulesDao;
import bouda.med.company.dao.SousModulesDao;
import bouda.med.company.exception.UnauthorizedOperationException;
import bouda.med.company.models.Modules;
import bouda.med.company.models.SousModules;
import bouda.med.company.models.access.ProjectAccessChecker;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PMSousModulesServiceImpl implements PMSousModulesService {

    private final SousModulesDao sousModulesDao;
    private final ModulesDao modulesDao;
    private final ProjectAccessChecker projectAccessChecker;

    @Override
    public SousModulesResponseDto createSousModules(SousModulesRequestDto request) {
        String moduleId = request.getModule();
        if (moduleId == null) {
            throw new IllegalArgumentException("Module ID is required to create a SousModule");
        }

        // Check if PM has access to this module (and consequently its project)
        projectAccessChecker.verifyAccessToEntity(moduleId, Modules.class);

        Modules module = modulesDao.findById(moduleId)
                .orElseThrow(() -> new RuntimeException("Module not found"));

        if (module.getSousModules() != null && module.getSousModules().size() > 0) {
            if (module.getSousModules().size() > 1) {
                // If there's already more than 1, we can't be sure which to override/delete based on original logic, but original logic was buggy.
                // Replicating original logic's intent: A module can only have one SousModule that matches its name if it has chapters? The original logic is a bit tangled.
                // Let's keep it simple or match the original:
                if (module.getSousModules().get(0).getName().equals(module.getName()) && module.getSousModules().get(0).getChapitres() != null && module.getSousModules().get(0).getChapitres().size() > 0) {
                    throw new UnauthorizedOperationException("le module ne peut pas avoir plus d'un sous-module");
                }
            } else if (module.getSousModules().size() == 1) {
                SousModules existingSousModules = module.getSousModules().get(0);
                if (existingSousModules.getName().equals(module.getName()) && existingSousModules.getChapitres() != null && existingSousModules.getChapitres().size() > 0) {
                     throw new UnauthorizedOperationException("le module ne peut pas avoir plus d'un sous-module");
                }
                sousModulesDao.delete(existingSousModules);
            }
        }

        SousModules sousModules = SousModules.builder()
                .name(request.getName())
                .description(request.getDescription())
                .start_date(request.getStart_date())
                .end_date(request.getEnd_date())
                .active(request.getActive() != null ? request.getActive() : true)
                .module(module)
                .build();
        
        SousModules savedSousModules = sousModulesDao.save(sousModules);
       
        return convertToResponseDto(savedSousModules);
    }

    @Override
    public SousModulesResponseDto updateSousModules(String id, SousModulesRequestDto request) {
        // Check if PM has access to this sous-module
        projectAccessChecker.verifyAccessToEntity(id, SousModules.class);

        SousModules existingSousModules = sousModulesDao.findById(id)
                .orElseThrow(() -> new RuntimeException("SousModules not found"));
        
        if (request.getModule() != null && !request.getModule().equals(existingSousModules.getModule().getId())) {
            // If changing module, check access to the new module
            projectAccessChecker.verifyAccessToEntity(request.getModule(), Modules.class);
        }
        
        updateSousModulesFromRequest(request, existingSousModules);
        SousModules updatedSousModules = sousModulesDao.save(existingSousModules);
        return convertToResponseDto(updatedSousModules);
    }

    @Override
    public void deleteSousModules(String id) {
        // Check if PM has access to this sous-module
        projectAccessChecker.verifyAccessToEntity(id, SousModules.class);
        sousModulesDao.deleteById(id);
    }

    @Override
    public SousModulesResponseDto getSousModulesById(String id) {
        // Check if PM has access to this sous-module
        projectAccessChecker.verifyAccessToEntity(id, SousModules.class);

        SousModules sousModules = sousModulesDao.findById(id)
                .orElseThrow(() -> new RuntimeException("SousModules not found"));
        return convertToResponseDto(sousModules);
    }

    @Override
    public List<SousModulesResponseDto> getAllSousModuless() {
        // Needs a custom query to get all sous-modules for a PM's projects.
        // For simplicity and to follow the ProjectAccessChecker pattern:
        // PM should probably fetch subjects via Projects -> Modules -> SousModules, 
        // or we need a specific DAO method.
        // I will throw UnsupportedOperationException if this isn't strictly needed without a specific module context.
        throw new UnsupportedOperationException("Fetch all sous-modules globally is not supported for PM. Use getSousModulessByModule instead.");
    }

    @Override
    public List<SousModulesResponseDto> getSousModulessByModule(String moduleId) {
        // Check access to the module first
        projectAccessChecker.verifyAccessToEntity(moduleId, Modules.class);

        return sousModulesDao.findByModuleId(moduleId).stream()
                .map(this::convertToResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<SousModulesResponseDto> getActiveSousModuless(Boolean active) {
         throw new UnsupportedOperationException("Fetch active sous-modules globally is not supported for PM. Use getSousModulessByModule instead.");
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
