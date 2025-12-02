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
import bouda.med.company.repositories.filemanagement.FileDirectoryRepository;
import bouda.med.company.repositories.filemanagement.ProjetFileStructureRepository;
import bouda.med.company.services.filemanagement.FolderStructureService;
import bouda.med.company.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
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
    private final ProjetFileStructureRepository projetFileStructureRepository;
    private final FileDirectoryRepository fileDirectoryRepository;
    private final SecurityUtils securityUtils;

    /**
     * Récupère tous les projets avec leur hiérarchie complète et crée les structures de dossiers
     */
    @Transactional
    public List<ProjectHierarchyDto> getAllProjectsWithHierarchy() {
        log.info("Récupération de tous les projets avec hiérarchie complète");
        
        try {
            List<Projet> projets = projetDao.findAll();
            
            if (projets.isEmpty()) {
                log.info("Aucun projet trouvé");
                return Collections.emptyList();
            }
            
            List<ProjectHierarchyDto> projectHierarchies = projets.stream()
                    .map(this::convertToProjectHierarchy)
                    .collect(Collectors.toList());
            
            log.info("Récupéré {} projets avec hiérarchie", projectHierarchies.size());
            return projectHierarchies;
            
        } catch (Exception e) {
            log.error("Erreur lors de la récupération des projets avec hiérarchie", e);
            return Collections.emptyList();
        }
    }

    /**
     * Récupère les projets actifs avec leur hiérarchie
     */
    @Transactional
    public List<ProjectHierarchyDto> getActiveProjectsWithHierarchy() {
        log.info("Récupération des projets actifs avec hiérarchie");
        
        try {
            List<Projet> activeProjects = projetDao.findByIsActive(true);
            
            List<ProjectHierarchyDto> projectHierarchies = activeProjects.stream()
                    .map(this::convertToProjectHierarchy)
                    .collect(Collectors.toList());
            
            log.info("Récupéré {} projets actifs avec hiérarchie", projectHierarchies.size());
            return projectHierarchies;
            
        } catch (Exception e) {
            log.error("Erreur lors de la récupération des projets actifs avec hiérarchie", e);
            return Collections.emptyList();
        }
    }

    /**
     * Récupère un projet spécifique avec sa hiérarchie
     */
    @Transactional
    public Optional<ProjectHierarchyDto> getProjectWithHierarchy(String projectId) {
        log.info("Récupération du projet {} avec hiérarchie", projectId);
        
        try {
            Optional<Projet> projet = projetDao.findById(projectId);
            
            if (projet.isEmpty()) {
                log.warn("Projet non trouvé: {}", projectId);
                return Optional.empty();
            }
            
            ProjectHierarchyDto hierarchy = convertToProjectHierarchy(projet.get());
            log.info("Projet {} récupéré avec hiérarchie", projectId);
            return Optional.of(hierarchy);
            
        } catch (Exception e) {
            log.error("Erreur lors de la récupération du projet {} avec hiérarchie", projectId, e);
            return Optional.empty();
        }
    }

    /**
     * Récupère les projets d'un utilisateur connecté avec hiérarchie
     */
    @Transactional
    public List<ProjectHierarchyDto> getCurrentUserProjectsWithHierarchy() {
        try {
            String userId = securityUtils.getCurrentUserIdOrThrow();
            log.info("Récupération des projets de l'utilisateur {} avec hiérarchie", userId);
            
            List<Projet> userProjects = projetDao.findByChefId(userId);
            
            List<ProjectHierarchyDto> projectHierarchies = userProjects.stream()
                    .map(this::convertToProjectHierarchy)
                    .collect(Collectors.toList());
            
            log.info("Récupéré {} projets pour l'utilisateur {} avec hiérarchie", 
                    projectHierarchies.size(), userId);
            return projectHierarchies;
            
        } catch (Exception e) {
            log.error("Erreur lors de la récupération des projets utilisateur avec hiérarchie", e);
            return Collections.emptyList();
        }
    }

    /**
     * Convertit un projet en DTO avec hiérarchie complète
     */
    private ProjectHierarchyDto convertToProjectHierarchy(Projet projet) {
        log.debug("Conversion du projet {} en hiérarchie", projet.getName());
        
        // Récupérer ou créer la structure de dossiers
        ProjetFileStructure fileStructure = ensureProjectFolderStructure(projet);
        
        // Récupérer tous les modules du projet
        List<Modules> modules = modulesDao.findByProjetProjectID(projet.getProjectID());
        
        // Convertir les modules en DTO avec leurs sous-modules
        List<ModuleHierarchyDto> moduleHierarchies = modules.stream()
                .map(module -> convertToModuleHierarchy(module, fileStructure))
                .collect(Collectors.toList());
        
        // Calculer les statistiques
        int totalSubModules = moduleHierarchies.stream()
                .mapToInt(ModuleHierarchyDto::getTotalSousModules)
                .sum();
        
        int activeModules = (int) modules.stream()
                .filter(module -> Boolean.TRUE.equals(module.getIs_active()))
                .count();
        
        // Informations sur les dossiers
        String rootPath = "/" + (fileStructure != null ? fileStructure.getNom() : "Structure_" + projet.getName());
        String meetingsPath = rootPath + "/Reunions";
        String modulesPath = rootPath + "/Modules";
        
        return ProjectHierarchyDto.builder()
                .projectId(projet.getProjectID())
                .name(projet.getName())
                .description(projet.getDescription())
                .startDate(projet.getStart_date())
                .endDate(projet.getEnd_date())
                .isActive(projet.isActive())
                .note(projet.getNote())
                .chefId(projet.getChef() != null ? projet.getChef().getId() : null)
                .chefNom(projet.getChef() != null ? projet.getChef().getNom() : null)
                .chefPrenom(projet.getChef() != null ? projet.getChef().getPrenom() : null)
                .chefEmail(projet.getChef() != null ? projet.getChef().getEmail() : null)
                .fileStructureId(fileStructure != null ? fileStructure.getId() : null)
                .fileStructureName(fileStructure != null ? fileStructure.getNom() : null)
                .hasFileStructure(fileStructure != null)
                .totalFiles(fileStructure != null ? fileStructure.getNombreTotalFichiers() : 0)
                .totalSizeBytes(fileStructure != null ? fileStructure.getTailleTotaleBytes() : 0L)
                .modules(moduleHierarchies)
                .totalModules(modules.size())
                .activeModules(activeModules)
                .totalSubModules(totalSubModules)
                .foldersCreated(fileStructure != null)
                .rootFolderPath(rootPath)
                .meetingsFolderPath(meetingsPath)
                .modulesFolderPath(modulesPath)
                .build();
    }

    /**
     * Convertit un module en DTO avec hiérarchie
     */
    private ModuleHierarchyDto convertToModuleHierarchy(Modules module, ProjetFileStructure fileStructure) {
        log.debug("Conversion du module {} en hiérarchie", module.getName());
        
        // Récupérer ou créer le dossier du module
        FileDirectory moduleFolder = ensureModuleFolderStructure(module);
        
        // Récupérer tous les sous-modules
        List<SousModules> sousModules = sousModulesDao.findByModuleId(module.getId());
        
        // Convertir les sous-modules en DTO
        List<SousModuleHierarchyDto> sousModuleHierarchies = sousModules.stream()
                .map(sousModule -> convertToSousModuleHierarchy(sousModule, moduleFolder))
                .collect(Collectors.toList());
        
        int activeSousModules = (int) sousModules.stream()
                .filter(sm -> Boolean.TRUE.equals(sm.getActive()))
                .count();
        
        // Informations sur le dossier
        String folderPath = moduleFolder != null ? moduleFolder.getCheminComplet() : 
                           "/Modules/" + sanitizeName(module.getName());
        String folderName = moduleFolder != null ? moduleFolder.getNom() : sanitizeName(module.getName());
        
        return ModuleHierarchyDto.builder()
                .id(module.getId())
                .name(module.getName())
                .description(module.getDescription())
                .startDate(module.getStart_date())
                .endDate(module.getEnd_date())
                .isActive(module.getIs_active())
                .noteMo(module.getNote_mo())
                .codeModule(module.getCode_module())
                .type(module.getType())
                .encadrantId(module.getEncadrant() != null ? module.getEncadrant().getId() : null)
                .encadrantNom(module.getEncadrant() != null ? module.getEncadrant().getNom() : null)
                .encadrantPrenom(module.getEncadrant() != null ? module.getEncadrant().getPrenom() : null)
                .encadrantEmail(module.getEncadrant() != null ? module.getEncadrant().getEmail() : null)
                .sousModules(sousModuleHierarchies)
                .totalSousModules(sousModules.size())
                .activeSousModules(activeSousModules)
                .folderCreated(moduleFolder != null)
                .folderPath(folderPath)
                .folderName(folderName)
                .filesCount(moduleFolder != null ? moduleFolder.getNombreTotalFichiers() : 0)
                .folderSizeBytes(moduleFolder != null ? moduleFolder.getTailleTotaleBytes() : 0L)
                .build();
    }

    /**
     * Convertit un sous-module en DTO
     */
    private SousModuleHierarchyDto convertToSousModuleHierarchy(SousModules sousModule, FileDirectory moduleFolder) {
        log.debug("Conversion du sous-module {} en hiérarchie", sousModule.getName());
        
        // Récupérer ou créer le dossier du sous-module
        FileDirectory sousModuleFolder = ensureSousModuleFolderStructure(sousModule);
        
        String folderPath = sousModuleFolder != null ? sousModuleFolder.getCheminComplet() : 
                           (moduleFolder != null ? moduleFolder.getCheminComplet() + "/" + sanitizeName(sousModule.getName()) :
                            "/Modules/" + sanitizeName(sousModule.getModule().getName()) + "/" + sanitizeName(sousModule.getName()));
        String folderName = sousModuleFolder != null ? sousModuleFolder.getNom() : sanitizeName(sousModule.getName());
        
        return SousModuleHierarchyDto.builder()
                .id(sousModule.getId())
                .name(sousModule.getName())
                .description(sousModule.getDescription())
                .startDate(sousModule.getStart_date())
                .endDate(sousModule.getEnd_date())
                .active(sousModule.getActive())
                .noteSousModule(sousModule.getNote_sous_module())
                .moduleId(sousModule.getModule() != null ? sousModule.getModule().getId() : null)
                .moduleName(sousModule.getModule() != null ? sousModule.getModule().getName() : null)
                .folderCreated(sousModuleFolder != null)
                .folderPath(folderPath)
                .folderName(folderName)
                .filesCount(sousModuleFolder != null ? sousModuleFolder.getNombreTotalFichiers() : 0)
                .folderSizeBytes(sousModuleFolder != null ? sousModuleFolder.getTailleTotaleBytes() : 0L)
                .totalChapitres(sousModule.getChapitres() != null ? sousModule.getChapitres().size() : 0)
                .build();
    }

    /**
     * S'assure que la structure de dossiers du projet existe
     */
    private ProjetFileStructure ensureProjectFolderStructure(Projet projet) {
        try {
            return folderStructureService.getProjectFileStructure(projet.getProjectID())
                    .orElseGet(() -> {
                        log.info("Création de la structure de dossiers pour le projet: {}", projet.getName());
                        return folderStructureService.createProjectFolderStructure(projet);
                    });
        } catch (Exception e) {
            log.error("Erreur lors de la création de la structure de dossiers pour le projet: {}", 
                    projet.getName(), e);
            return null;
        }
    }

    /**
     * S'assure que le dossier du module existe
     */
    private FileDirectory ensureModuleFolderStructure(Modules module) {
        try {
            return folderStructureService.createModuleFolder(module);
        } catch (Exception e) {
            log.error("Erreur lors de la création du dossier pour le module: {}", module.getName(), e);
            return null;
        }
    }

    /**
     * S'assure que le dossier du sous-module existe
     */
    private FileDirectory ensureSousModuleFolderStructure(SousModules sousModule) {
        try {
            return folderStructureService.createSousModuleFolder(sousModule);
        } catch (Exception e) {
            log.error("Erreur lors de la création du dossier pour le sous-module: {}", 
                    sousModule.getName(), e);
            return null;
        }
    }

    /**
     * Force la création des structures de dossiers pour tous les projets
     */
    @Transactional
    public void ensureAllProjectsFolderStructures() {
        log.info("Vérification et création des structures de dossiers pour tous les projets");
        
        List<Projet> allProjects = projetDao.findAll();
        int created = 0;
        
        for (Projet projet : allProjects) {
            try {
                if (!folderStructureService.hasProjectFolderStructure(projet.getProjectID())) {
                    folderStructureService.createProjectFolderStructure(projet);
                    created++;
                    log.info("Structure créée pour le projet: {}", projet.getName());
                }
                
                // Créer les dossiers pour tous les modules
                List<Modules> modules = modulesDao.findByProjetProjectID(projet.getProjectID());
                for (Modules module : modules) {
                    folderStructureService.createModuleFolder(module);
                    
                    // Créer les dossiers pour tous les sous-modules
                    List<SousModules> sousModules = sousModulesDao.findByModuleId(module.getId());
                    for (SousModules sousModule : sousModules) {
                        folderStructureService.createSousModuleFolder(sousModule);
                    }
                }
                
            } catch (Exception e) {
                log.error("Erreur lors de la création de la structure pour le projet: {}", 
                        projet.getName(), e);
            }
        }
        
        log.info("Structures de dossiers vérifiées. {} nouvelles structures créées.", created);
    }
    
    /**
     * Crée la structure de dossiers pour un projet spécifique
     */
    @Transactional
    public void createFolderStructureForProject(String projectId) {
        log.info("Création de la structure de dossiers pour le projet: {}", projectId);
        
        Optional<Projet> projetOpt = projetDao.findById(projectId);
        if (projetOpt.isEmpty()) {
            throw new RuntimeException("Projet non trouvé: " + projectId);
        }
        
        Projet projet = projetOpt.get();
        
        try {
            // Créer la structure de fichiers principale
            ProjetFileStructure fileStructure = folderStructureService.createProjectFolderStructure(projet);
            log.info("Structure de fichiers créée avec l'ID: {}", fileStructure.getId());
            
            // Créer les dossiers pour tous les modules
            List<Modules> modules = modulesDao.findByProjetProjectID(projet.getProjectID());
            for (Modules module : modules) {
                folderStructureService.createModuleFolder(module);
                
                // Créer les dossiers pour tous les sous-modules
                List<SousModules> sousModules = sousModulesDao.findByModuleId(module.getId());
                for (SousModules sousModule : sousModules) {
                    folderStructureService.createSousModuleFolder(sousModule);
                }
            }
            
            log.info("Structure de dossiers créée avec succès pour le projet: {}", projet.getName());
            
        } catch (Exception e) {
            log.error("Erreur lors de la création de la structure de dossiers pour le projet: {}", 
                    projet.getName(), e);
            throw new RuntimeException("Erreur lors de la création de la structure de dossiers", e);
        }
    }
    
    /**
     * Crée les structures de dossiers pour tous les projets
     */
    @Transactional
    public void createAllFolderStructures() {
        log.info("Création des structures de dossiers pour tous les projets");
        
        List<Projet> allProjects = projetDao.findAll();
        int created = 0;
        
        for (Projet projet : allProjects) {
            try {
                // Toujours créer la structure, même si elle existe déjà
                ProjetFileStructure fileStructure = folderStructureService.createProjectFolderStructure(projet);
                log.info("Structure créée pour le projet: {}", projet.getName());
                created++;
                
                // Créer les dossiers pour tous les modules
                List<Modules> modules = modulesDao.findByProjetProjectID(projet.getProjectID());
                for (Modules module : modules) {
                    folderStructureService.createModuleFolder(module);
                    
                    // Créer les dossiers pour tous les sous-modules
                    List<SousModules> sousModules = sousModulesDao.findByModuleId(module.getId());
                    for (SousModules sousModule : sousModules) {
                        folderStructureService.createSousModuleFolder(sousModule);
                    }
                }
                
            } catch (Exception e) {
                log.error("Erreur lors de la création de la structure pour le projet: {}", 
                        projet.getName(), e);
            }
        }
        
        log.info("Structures de dossiers créées. {} structures créées.", created);
    }

    /**
     * Sanitise un nom pour l'utiliser comme nom de dossier
     */
    private String sanitizeName(String name) {
        if (name == null) return "Unnamed";
        
        return name.replaceAll("[^a-zA-Z0-9\\s\\-_]", "")
                   .replaceAll("\\s+", "_")
                   .trim();
    }
}