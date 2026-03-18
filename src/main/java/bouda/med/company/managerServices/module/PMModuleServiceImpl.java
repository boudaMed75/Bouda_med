package bouda.med.company.managerServices.module;

import bouda.med.company.DTO.ModulesDTO.ModulesDto;
import bouda.med.company.DTO.SousModules.SousModulesRequestDto;
import bouda.med.company.DTO.encadrantModule.EncadrantSimpleDto;
import bouda.med.company.DTO.encadrantModule.ModuleWithEncadrantDto;
import bouda.med.company.dao.ModulesDao;
import bouda.med.company.dao.ProjetDao;
import bouda.med.company.models.Modules;
import bouda.med.company.models.Projet;
import bouda.med.company.models.access.ProjectAccessChecker;
import bouda.med.company.services.SousModulesService.SousModulesService;
import bouda.med.company.user.User;
import bouda.med.company.user.UserDao;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PMModuleServiceImpl implements PMModuleService {

    private final ModulesDao modulesDao;
    private final ProjetDao projetRepository;
    private final UserDao userRepository;
    private final SousModulesService sousModulesService;
    private final ProjectAccessChecker projectAccessChecker;

    @Override
    public ModuleWithEncadrantDto createModules(ModulesDto dto) {
        if (dto.getPro() == null) {
            throw new IllegalArgumentException("Project ID is required to create a module");
        }
        
        // Ensure PM has access to the project
        projectAccessChecker.verifyProjectAccess(dto.getPro());

        Modules modules = convertToEntity(dto);
        Modules savedModules = modulesDao.save(modules);

        // Auto-create default sous-module
        sousModulesService.createSousModules(SousModulesRequestDto.builder()
                .name(modules.getName())
                .end_date(modules.getEnd_date())
                .start_date(modules.getStart_date())
                .description(modules.getDescription())
                .active(true)
                .module(savedModules.getId()).build()
        );

        return convertToModuleWithEncadrantDto(savedModules);
    }

    @Override
    public ModuleWithEncadrantDto updateModules(String id, ModulesDto dto) {
        // Ensure PM has access to this module
        projectAccessChecker.verifyAccessToEntity(id, Modules.class);

        Modules existingModules = modulesDao.findById(id)
                .orElseThrow(() -> new RuntimeException("Modules not found with id: " + id));

        if (dto.getPro() != null && !dto.getPro().equals(existingModules.getProjet().getProjectID())) {
            // Verify access to the new project if changing
            projectAccessChecker.verifyProjectAccess(dto.getPro());
        }

        updateEntityFromDto(dto, existingModules);
        Modules updatedModules = modulesDao.save(existingModules);
        return convertToModuleWithEncadrantDto(updatedModules);
    }

    @Override
    public void deleteModules(String id) {
        // Ensure PM has access to this module
        projectAccessChecker.verifyAccessToEntity(id, Modules.class);
        modulesDao.deleteById(id);
    }

    @Override
    public ModuleWithEncadrantDto getModulesById(String id) {
        // Ensure PM has access to this module
        projectAccessChecker.verifyAccessToEntity(id, Modules.class);

        Modules modules = modulesDao.findById(id)
                .orElseThrow(() -> new RuntimeException("Modules not found with id: " + id));
        return convertToModuleWithEncadrantDto(modules);
    }

    @Override
    public List<ModuleWithEncadrantDto> getModulessByProjectId(String projectId) {
        // Ensure PM has access to the project
        projectAccessChecker.verifyProjectAccess(projectId);

        return modulesDao.findByProjetProjectID(projectId).stream()
                .map(this::convertToModuleWithEncadrantDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<ModuleWithEncadrantDto> getModulessByUserId(String userId) {
        // Find modules for this user that are in projects accessible by this PM
        // To simplify, find all for user and filter using projectAccessChecker
        // Or write a specific query in DAO. Since we don't have the pmId here, we'll fetch and filter.
        
        List<Modules> userModules = modulesDao.findByEncadrantId(userId);
        return userModules.stream()
                .filter(m -> {
                    try {
                        projectAccessChecker.verifyAccessToEntity(m.getId(), Modules.class);
                        return true;
                    } catch (Exception e) {
                        return false; // exclude modules PM doesn't have access to
                    }
                })
                .map(this::convertToModuleWithEncadrantDto)
                .collect(Collectors.toList());
    }

    @Override
    public Map<String, String> getModuleIdAndNamesByProjectId(String projectId) {
        // Ensure PM has access to the project
        projectAccessChecker.verifyProjectAccess(projectId);

        return modulesDao.findByProjetProjectID(projectId).stream()
                .collect(Collectors.toMap(
                        Modules::getId,
                        Modules::getName
                ));
    }


    // ========================================================================
    // MAPPERS PRIVÉS
    // ========================================================================

    private Modules convertToEntity(ModulesDto dto) {
        Modules modules = new Modules();
        modules.setName(dto.getName());
        modules.setDescription(dto.getDescription());
        modules.setStart_date(dto.getStart_date());
        modules.setEnd_date(dto.getEnd_date());
        modules.setIs_active(dto.getIs_active());
        modules.setNote_mo(dto.getNote_mo());

        if (dto.getUser() != null) {
            User encadrant = userRepository.findById(dto.getUser())
                    .orElseThrow(() -> new RuntimeException("User not found with id: " + dto.getUser()));
            modules.setEncadrant(encadrant);
        }

        if (dto.getPro() != null) {
            Projet projet = projetRepository.findById(dto.getPro())
                    .orElseThrow(() -> new RuntimeException("Projet not found with id: " + dto.getPro()));
            modules.setProjet(projet);
        }

        return modules;
    }

    private void updateEntityFromDto(ModulesDto dto, Modules modules) {
        if (dto.getName() != null) {
            modules.setName(dto.getName());
        }
        if (dto.getDescription() != null) {
            modules.setDescription(dto.getDescription());
        }
        if (dto.getStart_date() != null) {
            modules.setStart_date(dto.getStart_date());
        }
        if (dto.getEnd_date() != null) {
            modules.setEnd_date(dto.getEnd_date());
        }
        if (dto.getIs_active() != null) {
            modules.setIs_active(dto.getIs_active());
        }
        if (dto.getNote_mo() != null) {
            modules.setNote_mo(dto.getNote_mo());
        }
        if (dto.getUser() != null) {
            User encadrant = userRepository.findById(dto.getUser())
                    .orElseThrow(() -> new RuntimeException("User not found with id: " + dto.getUser()));
            modules.setEncadrant(encadrant);
        }
        if (dto.getPro() != null) {
            Projet projet = projetRepository.findById(dto.getPro())
                    .orElseThrow(() -> new RuntimeException("Projet not found with id: " + dto.getPro()));
            modules.setProjet(projet);
        }
    }

    private ModuleWithEncadrantDto convertToModuleWithEncadrantDto(Modules module) {
        EncadrantSimpleDto encadrantDto = null;

        if (module.getEncadrant() != null) {
            User enc = module.getEncadrant();
            encadrantDto = EncadrantSimpleDto.builder()
                    .id(enc.getId())
                    .nom(enc.getNom())
                    .prenom(enc.getPrenom())
                    .email(enc.getEmail())
                    .build();
        }

        return ModuleWithEncadrantDto.builder()
                .id(module.getId())
                .name(module.getName())
                .description(module.getDescription())
                .start_date(module.getStart_date())
                .end_date(module.getEnd_date())
                .note_mo(module.getNote_mo())
                .code_module(module.getCode_module())
                .encadrant(encadrantDto)
                .build();
    }
}
