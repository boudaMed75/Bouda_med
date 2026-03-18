package bouda.med.company.encadrantsServices.dashboardService.impl;

import bouda.med.company.DTO.dashboard.DashboardContentSummaryDto;
import bouda.med.company.DTO.dashboard.EncadrantDashboardDto;
import bouda.med.company.DTO.dashboard.ModuleFullDto;
import bouda.med.company.DTO.dashboard.SousModuleFullDto;
import bouda.med.company.DTO.projet.ProjetResponseDto;
import bouda.med.company.dao.ModulesDao;
import bouda.med.company.encadrantsServices.dashboardService.EncadrantDashboardService;
import bouda.med.company.models.Modules;
import bouda.med.company.models.Projet;
import bouda.med.company.models.SousModules;
import bouda.med.company.security.SecurityUtils;
import bouda.med.company.services.ProjetService.ProjetService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EncadrantDashboardServiceImpl implements EncadrantDashboardService {

    private final SecurityUtils securityUtils;
    private final ModulesDao modulesDao;
    private final ProjetService projetService;

    @Override
    public EncadrantDashboardDto getFullDashboardData() {
        String encadrantId = securityUtils.getCurrentUserIdOrThrow();

        // 1. Get Active Modules for Encadrant
        List<Modules> activeModules = modulesDao.findActiveModulesByEncadrantId(encadrantId);

        if (activeModules.isEmpty()) {
            return EncadrantDashboardDto.builder()
                    .modules(new ArrayList<>())
                    .build();
        }

        // 2. Identify the active project (Start with the first module's project for
        // simplicity)
        // In a real scenario, we might need a more complex strategy if multiple active
        // projects exist.
        Projet activeProject = activeModules.get(0).getProjet();
        ProjetResponseDto projectDto = projetService.convertToResponseDto(activeProject);

        // 3. Map Modules to Full DTOs
        List<ModuleFullDto> modulesDtos = activeModules.stream()
                .filter(m -> m.getProjet().getProjectID().equals(activeProject.getProjectID())) // Ensure we stick to
                                                                                                // one project context
                .map(this::mapModuleToFullDto)
                .collect(Collectors.toList());

        return EncadrantDashboardDto.builder()
                .project(projectDto)
                .modules(modulesDtos)
                .build();
    }

    private ModuleFullDto mapModuleToFullDto(Modules module) {
        List<SousModuleFullDto> sousModulesDtos = (module.getSousModules() == null) ? new ArrayList<>()
                : module.getSousModules().stream()
                        .map(this::mapSousModuleToFullDto)
                        .collect(Collectors.toList());

        return ModuleFullDto.builder()
                .id(module.getId())
                .name(module.getName())
                .description(module.getDescription())
                .code_module(module.getCode_module())
                .start_date(module.getStart_date())
                .end_date(module.getEnd_date())
                .sousModules(sousModulesDtos)
                .build();
    }

    private SousModuleFullDto mapSousModuleToFullDto(SousModules sm) {
        List<DashboardContentSummaryDto> chapitres = (sm.getChapitres() == null) ? new ArrayList<>()
                : sm.getChapitres().stream()
                        .map(c -> new DashboardContentSummaryDto(c.getId(), c.getName(),
                                DashboardContentSummaryDto.ContentType.CHAPITRE))
                        .collect(Collectors.toList());

        List<DashboardContentSummaryDto> tds = (sm.getTravauxDiriges() == null) ? new ArrayList<>()
                : sm.getTravauxDiriges().stream()
                        .map(td -> new DashboardContentSummaryDto(td.getId(), td.getTitre(),
                                DashboardContentSummaryDto.ContentType.TD))
                        .collect(Collectors.toList());

        List<DashboardContentSummaryDto> tps = (sm.getTravauxPratiques() == null) ? new ArrayList<>()
                : sm.getTravauxPratiques().stream()
                        .map(tp -> new DashboardContentSummaryDto(tp.getId(), tp.getTitre(),
                                DashboardContentSummaryDto.ContentType.TP))
                        .collect(Collectors.toList());

        return SousModuleFullDto.builder()
                .id(sm.getId())
                .name(sm.getName())
                .description(sm.getDescription())
                .active(sm.getActive()) // Using 'active' as per SousModules entity definition
                .chapitres(chapitres)
                .travauxDiriges(tds)
                .travauxPratiques(tps)
                .build();
    }
}
