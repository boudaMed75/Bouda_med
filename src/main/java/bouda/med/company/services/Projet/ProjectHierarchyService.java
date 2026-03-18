package bouda.med.company.services.Projet;

import bouda.med.company.DTO.modules.ModuleHierarchyDto;
import bouda.med.company.DTO.projet.ProjectHierarchyDto;
import bouda.med.company.DTO.SousModule.SousModuleHierarchyDto;
import bouda.med.company.dao.ModulesDao;
import bouda.med.company.dao.ProjetDao;
import bouda.med.company.dao.SousModulesDao;
import bouda.med.company.models.Modules;
import bouda.med.company.models.Projet;
import bouda.med.company.models.SousModules;
import bouda.med.company.models.filemanagement.FileDirectory;
import bouda.med.company.models.filemanagement.ProjetFileStructure;
import bouda.med.company.services.filemanagement.FolderStructureService;
import bouda.med.company.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProjectHierarchyService {

    private final ProjetDao projetDao;
    private final ModulesDao modulesDao;
    private final SousModulesDao sousModulesDao;
    private final FolderStructureService folderStructureService;
    private final SecurityUtils securityUtils;

    // --- LECTURE ---

    @Transactional(readOnly = true)
    public List<ProjectHierarchyDto> getAllProjectsWithHierarchy() {
        return projetDao.findAll().stream().map(this::mapToProjectDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ProjectHierarchyDto> getActiveProjectsWithHierarchy() {
        return projetDao.findByIsActive(true).stream().map(this::mapToProjectDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Optional<ProjectHierarchyDto> getProjectWithHierarchy(String projectId) {
        return projetDao.findById(projectId).map(this::mapToProjectDto);
    }

    // --- ACTIONS ---

    public void synchronizeProjectStructure(String projectId) {
        folderStructureService.synchronizeProjectStructure(projectId);
    }

    public void synchronizeAllProjects() {
        folderStructureService.synchronizeAllProjects();
    }

    // --- MAPPERS (DTO) ---

    private ProjectHierarchyDto mapToProjectDto(Projet projet) {
        List<Modules> modules = modulesDao.findByProjetProjectID(projet.getProjectID());
        ProjetFileStructure structure = projet.getFileStructure();

        List<ModuleHierarchyDto> moduleDtos = modules.stream().map(this::mapToModuleDto).collect(Collectors.toList());
        
        String rootPath = (structure != null) ? "/" + structure.getNom() : null;

        return ProjectHierarchyDto.builder()
                .projectId(projet.getProjectID())
                .name(projet.getName())
                .description(projet.getDescription())
                .isActive(projet.isActive())
                // Infos Fichiers
                .hasFileStructure(structure != null)
                .fileStructureId(structure != null ? structure.getId() : null)
                .fileStructureName(structure != null ? structure.getNom() : null)
                .rootFolderPath(rootPath)
            
                // Hiérarchie
                .modules(moduleDtos)
                .totalModules(modules.size())
                .build();
    }

    private ModuleHierarchyDto mapToModuleDto(Modules module) {
        List<SousModules> sousModules = sousModulesDao.findByModuleId(module.getId());
        FileDirectory dir = module.getDirectory();

        List<SousModuleHierarchyDto> smDtos = sousModules.stream().map(this::mapToSousModuleDto).collect(Collectors.toList());

        return ModuleHierarchyDto.builder()
                .id(module.getId())
                .name(module.getName())
                .isActive(module.getIs_active())
                .folderCreated(dir != null)
                .folderPath(dir != null ? dir.getCheminComplet() : null)
                .sousModules(smDtos)
                .totalSousModules(sousModules.size())
                .build();
    }

    private SousModuleHierarchyDto mapToSousModuleDto(SousModules sm) {
        FileDirectory dir = sm.getDirectory();
        return SousModuleHierarchyDto.builder()
                .id(sm.getId())
                .name(sm.getName())
                .active(sm.getActive())
                .folderCreated(dir != null)
                .folderPath(dir != null ? dir.getCheminComplet() : null)
                .build();
    }
}