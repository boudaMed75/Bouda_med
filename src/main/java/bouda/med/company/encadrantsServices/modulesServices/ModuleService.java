package bouda.med.company.encadrantsServices.modulesServices;

import bouda.med.company.DTO.ModulesDTO.ModulesDto;
import bouda.med.company.DTO.ModulesDTO.ModulesReDto;
import bouda.med.company.DTO.ModulesDTO.ModulesWithCertificateDto;
import bouda.med.company.DTO.modules.ModuleWithCertificateStatusDto;
import bouda.med.company.DTO.certificat.ModuleCertificateDTO;
import bouda.med.company.DTO.projet.ProjectResDto;
import bouda.med.company.dao.ModulesDao;
import bouda.med.company.dao.ProjetDao;
import bouda.med.company.exception.EntityNotFoundException;
import bouda.med.company.models.Modules;
import bouda.med.company.models.Projet;
import bouda.med.company.models.access.ProjectAccessChecker;
import bouda.med.company.security.SecurityUtils;
import bouda.med.company.services.ModulesService.ModulesService;
import bouda.med.company.services.certificat.CertificateService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ModuleService {

    private final ModulesDao moduleRepository;
    private final ProjetDao projetRepository;
    private final SecurityUtils securityUtils;
    private final ModulesService modulesService;

    private final ProjectAccessChecker projectAccessChecker;
    private final CertificateService serviceCertificate;

    private ModulesReDto convertToReDto(Modules modules) {
        ModulesReDto reDto = new ModulesReDto();
        reDto.setId(modules.getId());
        reDto.setName(modules.getName());
        reDto.setDescription(modules.getDescription());
        reDto.setStart_date(modules.getStart_date());
        reDto.setEnd_date(modules.getEnd_date());
        reDto.setNote_mo(modules.getNote_mo());

        ProjectResDto projectResDto = ProjectResDto.builder()
                .id(modules.getProjet().getProjectID())
                .name(modules.getProjet().getName())
                .description(modules.getProjet().getDescription())
                .start_date(modules.getProjet().getStart_date())
                .end_date(modules.getProjet().getEnd_date())
                
                .build();

        reDto.setProject(projectResDto);
        
        
        if (modules.getEncadrant() != null) {
            reDto.setResponsable(modules.getEncadrant().getNom() + " " + modules.getEncadrant().getPrenom());
        }
        
        if (modules.getProjet() != null) {
            reDto.setProject_name(modules.getProjet().getName());
        }
        
        return reDto;
    }

    /**
     * Convertit un module en ModulesWithCertificateDto avec informations de certificat
     */
    private ModulesWithCertificateDto convertToModulesWithCertificate(Modules modules) {
        String userId = securityUtils.getCurrentUserIdOrThrow();
        
        // Récupérer les informations de certificat
        ModuleCertificateDTO certificateInfo = serviceCertificate.getModuleCertificateStatus(modules.getId(), userId);
        boolean hasCertificate = certificateInfo != null && certificateInfo.getIsValid();
        
        // Construire le ProjectResDto
        ProjectResDto projectResDto = null;
        if (modules.getProjet() != null) {
            projectResDto = ProjectResDto.builder()
                    .id(modules.getProjet().getProjectID())
                    .name(modules.getProjet().getName())
                    .description(modules.getProjet().getDescription())
                    .start_date(modules.getProjet().getStart_date())
                    .end_date(modules.getProjet().getEnd_date())
                    .build();
        }
        
        return ModulesWithCertificateDto.builder()
                .id(modules.getId())
                .name(modules.getName())
                .description(modules.getDescription())
                .start_date(modules.getStart_date())
                .end_date(modules.getEnd_date())
                .note_mo(modules.getNote_mo())
                .responsable(modules.getEncadrant() != null ? 
                    modules.getEncadrant().getNom() + " " + modules.getEncadrant().getPrenom() : null)
                .project_name(modules.getProjet() != null ? modules.getProjet().getName() : null)
                .project(projectResDto)
                .hasCertificate(hasCertificate)
                .certificateInfo(hasCertificate ? certificateInfo : null)
                .build();
    }

    /**
     * Convertit un module en ModuleWithCertificateStatusDto avec les informations de certificat
     */
    private ModuleWithCertificateStatusDto convertToModuleWithCertificateStatus(Modules modules) {
        String userId = securityUtils.getCurrentUserIdOrThrow();
        
        // Récupérer les informations de certificat
        ModuleCertificateDTO certificateInfo = serviceCertificate.getModuleCertificateStatus(modules.getId(), userId);
        boolean hasCertificate = serviceCertificate.hasModuleCertificate(modules.getId(), userId);
        boolean canRequest = serviceCertificate.canRequestCertificateForModule(modules.getId(), userId);
        
        // Informations sur le chef de département
        boolean hasChef = modules.getProjet() != null && modules.getProjet().getChef() != null;
        
        return ModuleWithCertificateStatusDto.builder()
                .id(modules.getId())
                .name(modules.getName())
                .description(modules.getDescription())
                .start_date(modules.getStart_date())
                .end_date(modules.getEnd_date())
                .note_mo(modules.getNote_mo())
                .responsable(modules.getEncadrant() != null ? 
                    modules.getEncadrant().getNom() + " " + modules.getEncadrant().getPrenom() : null)
                .projectName(modules.getProjet() != null ? modules.getProjet().getName() : null)
                .projectId(modules.getProjet() != null ? modules.getProjet().getProjectID() : null)
                .hasCertificate(hasCertificate)
                .isValidCertificate(certificateInfo != null ? certificateInfo.getIsValid() : false)
                .certificateStatus(certificateInfo != null ? certificateInfo.getStatus() : null)
                .certificatePermission(certificateInfo != null ? certificateInfo.getPermissions() : null)
                .certificateExpiresAt(certificateInfo != null ? certificateInfo.getExpiresAt() : null)
                .certificateToken(certificateInfo != null ? certificateInfo.getToken() : null)
                .hasChefDepartement(hasChef)
                .chefDepartementId(hasChef ? modules.getProjet().getChef().getId() : null)
                .chefDepartementName(hasChef ? 
                    modules.getProjet().getChef().getNom() + " " + modules.getProjet().getChef().getPrenom() :
                    "Aucun chef assigné")
                .canRequestCertificate(canRequest)
                .hasPendingRequest(false) // TODO: implémenter la vérification des demandes en cours
                .build();
    }

    /**
     * Récupère tous les modules pour l'utilisateur connecté dans un projet spécifique
     * @param projectId ID du projet
     * @return Liste des modules
     */
    public List<ModulesReDto> getCurrentUserModulesByProject(String projectId) {
        String userId = securityUtils.getCurrentUserIdOrThrow();
        return moduleRepository.findByEncadrantIdAndProjetProjectID(userId, projectId).stream()
                .map(this::convertToReDto)
                .collect(Collectors.toList());
    }

    /**
     * Récupère les modules de l'utilisateur connecté dans les projets actifs
     * @return Liste des modules de l'utilisateur dans les projets actifs
     */
    public List<ModulesReDto> getCurrentUserModulesInActiveProjects() {
        String userId = securityUtils.getCurrentUserIdOrThrow();
        Date today = new Date();
        
        List<Projet> activeProjects = projetRepository.findActiveProjects(today);
        System.out.println(activeProjects.size());
        for (Projet projet : activeProjects) {

            System.out.println(projet.getProjectID());
            
        }
        return activeProjects.stream()
                .flatMap(project -> 
                    moduleRepository.findByEncadrantIdAndProjetProjectID(userId, project.getProjectID()).stream().map(this::convertToReDto))
                .collect(Collectors.toList());
    }


    public List<ModulesReDto> getAllModules() {
        return moduleRepository.findByEncadrantId(securityUtils.getCurrentUserIdOrThrow()).stream()
                .map(this::convertToReDto)
                .collect(Collectors.toList());
    }

    /**
     * Récupère tous les modules avec informations de certificat pour l'utilisateur connecté
     * @return Liste des modules avec informations de certificat
     */
    public List<ModulesWithCertificateDto> getAllModulesWithCertificate() {
        return moduleRepository.findByEncadrantId(securityUtils.getCurrentUserIdOrThrow()).stream()
                .map(this::convertToModulesWithCertificate)
                .collect(Collectors.toList());
    }

    /**
     * Récupère les modules par projet avec informations de certificat
     * @param projectId ID du projet
     * @return Liste des modules avec informations de certificat
     */
    public List<ModulesWithCertificateDto> getCurrentUserModulesByProjectWithCertificate(String projectId) {
        String userId = securityUtils.getCurrentUserIdOrThrow();
        return moduleRepository.findByEncadrantIdAndProjetProjectID(userId, projectId).stream()
                .map(this::convertToModulesWithCertificate)
                .collect(Collectors.toList());
    }

    /**
     * Récupère les modules dans les projets actifs avec informations de certificat
     * @return Liste des modules avec informations de certificat
     */
    public List<ModulesWithCertificateDto> getCurrentUserModulesInActiveProjectsWithCertificate() {
        String userId = securityUtils.getCurrentUserIdOrThrow();
        Date today = new Date();
        
        List<Projet> activeProjects = projetRepository.findActiveProjects(today);
        return activeProjects.stream()
                .flatMap(project -> 
                    moduleRepository.findByEncadrantIdAndProjetProjectID(userId, project.getProjectID()).stream()
                        .map(this::convertToModulesWithCertificate))
                .collect(Collectors.toList());
    }


    public List<ModulesReDto> getAllMyModules() {
        return moduleRepository.findByEncadrantId(securityUtils.getCurrentUserIdOrThrow()).stream()
                .map(this::convertToReDto)
                .collect(Collectors.toList());

    }

    /**
     * Récupère tous les modules de l'utilisateur connecté avec les informations de certificat
     * @return Liste des modules avec statut de certificat
     */
    public List<ModuleWithCertificateStatusDto> getAllModulesWithCertificateStatus() {
        return moduleRepository.findByEncadrantId(securityUtils.getCurrentUserIdOrThrow()).stream()
                .map(this::convertToModuleWithCertificateStatus)
                .collect(Collectors.toList());
    }

    /**
     * Récupère les modules actifs avec informations de certificat
     * @return Liste des modules actifs avec statut de certificat
     */
    public List<ModuleWithCertificateStatusDto> getActiveModulesWithCertificateStatus() {
        String userId = securityUtils.getCurrentUserIdOrThrow();
        Date today = new Date();
        
        List<Projet> activeProjects = projetRepository.findActiveProjects(today);
        return activeProjects.stream()
                .flatMap(project -> 
                    moduleRepository.findByEncadrantIdAndProjetProjectID(userId, project.getProjectID()).stream()
                        .map(this::convertToModuleWithCertificateStatus))
                .collect(Collectors.toList());
    }

    /**
     * Récupère un module avec ses informations de certificat
     * @param moduleId ID du module
     * @return Module avec statut de certificat
     */
    public ModuleWithCertificateStatusDto getModuleWithCertificateStatus(String moduleId) {
        String userId = securityUtils.getCurrentUserIdOrThrow();
        Modules module = moduleRepository.findByIdAndEncadrantId(moduleId, userId)
                .orElseThrow(() -> new EntityNotFoundException("Module non trouvé ou accès non autorisé"));
        
        return convertToModuleWithCertificateStatus(module);
    }

    /**
     * Récupère les modules actifs de l'utilisateur connecté
     * @return Liste des modules actifs
     */



    
    public ModulesDto createModules(ModulesDto dto) {
        // Vérifier que l'utilisateur est chef du projet associé
        projectAccessChecker.verifyProjectAccess(dto.getPro());

        Projet projet = projetRepository.findById(dto.getPro())
                .orElseThrow(() -> new EntityNotFoundException("Projet non trouvé"));

        Modules module = new Modules();
        module.setName(dto.getName());
        module.setDescription(dto.getDescription());
        module.setStart_date(dto.getStart_date());
        module.setEnd_date(dto.getEnd_date());
        module.setProjet(projet);
        module.setNote_mo(dto.getNote_mo());
        // Set other fields as needed

        Modules savedModule = moduleRepository.save(module);
        return modulesService.convertToDto(savedModule);
    }

    public ModulesDto updateModules(String id, ModulesDto dto) {
        // Vérifier l'accès au module existant
        projectAccessChecker.verifyAccessToEntity(id, Modules.class);

        
        if(!serviceCertificate.hasFullAccess(id, securityUtils.getCurrentUserIdOrThrow())) {
            throw new SecurityException("Vous n'avez pas les droits pour modifier ce module");
        }


        Modules existingModule = moduleRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Module non trouvé"));

        // Vérifier que le nouveau projet (si changé) est accessible
        if (dto.getPro() != null && !dto.getPro().equals(existingModule.getProjet().getProjectID())) {
            projectAccessChecker.verifyProjectAccess(dto.getPro());
            Projet newProjet = projetRepository.findById(dto.getPro())
                    .orElseThrow(() -> new EntityNotFoundException("Nouveau projet non trouvé"));
            existingModule.setProjet(newProjet);
        }

        existingModule.setName(dto.getName());
        existingModule.setDescription(dto.getDescription());
        existingModule.setStart_date(dto.getStart_date());
        existingModule.setEnd_date(dto.getEnd_date());
        existingModule.setNote_mo(dto.getNote_mo());
        // Update other fields as needed

        Modules updatedModule = moduleRepository.save(existingModule);
        return modulesService.convertToDto(updatedModule);
    }

    public void deleteModules(String id) {
        // Vérifier l'accès avant suppression
        projectAccessChecker.verifyAccessToEntity(id, Modules.class);
        if(!serviceCertificate.hasFullAccess(id, securityUtils.getCurrentUserIdOrThrow())) {
            throw new SecurityException("Vous n'avez pas les droits pour supprimer ce module");
        }
        
        Modules module = moduleRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Module non trouvé"));
        
        moduleRepository.delete(module);
    }

    public ModulesDto getModulesById(String id) {
        // Vérifier l'accès avant récupération
        projectAccessChecker.verifyAccessToEntity(id, Modules.class);
        
        Modules module = moduleRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Module non trouvé"));
        
        return modulesService.convertToDto(module);
    }

    public List<ModulesReDto> getModulessByProjectId(String projectId) {
        // Vérifier l'accès au projet
        projectAccessChecker.verifyProjectAccess(projectId);
        
        return moduleRepository.findByProjetProjectID(projectId).stream()
                .map(this::convertToReDto)
                .collect(Collectors.toList());
    }

   

   
}


