package bouda.med.company.services.certificat;

import bouda.med.company.DTO.certificat.CertificateRequestResponseDTO;
import bouda.med.company.DTO.certificat.ModuleCertificateDTO;
import bouda.med.company.DTO.certificat.UserCertificateManagementDTO;
import bouda.med.company.dao.ModulesDao;
import bouda.med.company.exception.EntityNotFoundException;
import bouda.med.company.models.*;
import bouda.med.company.repositories.CertificateRequestRepository;
import bouda.med.company.repositories.ModuleCertificateRepository;
import bouda.med.company.security.SecurityUtils;
import bouda.med.company.user.UserDao;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.ArrayList;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CertificateService {

    private final UserDao userDao;
    
    private final ModuleCertificateRepository certificateRepository;
    private final CertificateRequestRepository requestRepository;
    private final ModulesDao modulesDao;
    private final SecurityUtils securityUtils;
    

    
    
    /**
     * Demande d'accès à un module par un encadrant
     */
    @Transactional
    public CertificateRequest requestModuleAccess(String moduleId ,
                                                  String reason, CertificatePermission permission, 
                                                  int duration, TimeUnit timeUnit) {
        Modules module = modulesDao.findByIdAndEncadrantId(moduleId,securityUtils.getCurrentUserIdOrThrow())
            .orElseThrow(() -> new EntityNotFoundException("Module not found or you are not authorized to access it"));

        
        System.out.println(module.getName());
        // Vérifier que le module est actif
        if (!isModuleActive(module)) {
            throw new IllegalStateException("Cannot request access for inactive module");
        }
        
        // Vérifier que l'encadrant n'a pas déjà une demande en attente
        Optional<CertificateRequest> existingRequest = requestRepository
            .findByModuleIdAndEncadrantIdAndStatus(module.getId(),module.getEncadrant().getId(), RequestStatus.PENDING);
        
        if (existingRequest.isPresent()) {
            throw new IllegalStateException("You already have a pending request for this module");
        }
        
        // Vérifier que l'encadrant n'a pas déjà un certificat valide
        Date now = new Date();
        Optional<ModuleCertificate> existingCertificate = certificateRepository
            .findActiveCertificateForUserAndModule(module.getId(),module.getEncadrant().getId(), now);
        
        if (existingCertificate.isPresent()) {
            throw new IllegalStateException("You already have a valid certificate for this module");
        }
        
        CertificateRequest request = CertificateRequest.builder()
            .module(module)
            .encadrant(module.getEncadrant())
            .reason(reason)
            .requestedPermission(permission)
            .desiredExpiration(calculateExpirationDate(duration, timeUnit))
            .build();
        
        return requestRepository.save(request);
    }
    
    /**
     * Approbation d'une demande par le chef de projet
     */
    @Transactional
    public boolean approveCertificateRequest(String requestId ,
                                                 CertificatePermission finalPermission, 
                                                 int duration, TimeUnit timeUnit) {
        
        CertificateRequest request = requestRepository.findById(requestId)
            .orElseThrow(() -> new IllegalArgumentException("Request not found"));
        
        // Vérifier que l'utilisateur est bien le chef de projet
        System.out.println(request.getModule().getProjet().getChef().getId());
        System.out.println(securityUtils.getCurrentUserIdOrThrow());
        if (!request.getModule().getProjet().getChef().getId().equals(securityUtils.getCurrentUserIdOrThrow())) {
            throw new SecurityException("Only project chef can approve certificate requests");
        }
        
        // Vérifier que le module est toujours actif
        if (!isModuleActive(request.getModule())) {
            throw new IllegalStateException("Cannot approve certificate for inactive module");
        }
        
        // Mettre à jour la demande
        request.setStatus(RequestStatus.APPROVED);
        request.setReviewedBy(userDao.findById(securityUtils.getCurrentUserIdOrThrow())
            .orElseThrow(() -> new EntityNotFoundException("User not found")));
        request.setReviewedAt(new Date());
        
        // Créer le certificat
        ModuleCertificate certificate = ModuleCertificate.builder()
            .module(request.getModule())
            .encadrant(request.getEncadrant())
            .permissions(finalPermission)
            .expiresAt(calculateExpirationDate(duration, timeUnit))
            .token(generateSecureToken())
            .approvedBy(userDao.findById(securityUtils.getCurrentUserIdOrThrow())
            .orElseThrow(() -> new EntityNotFoundException("User not found")))
            .approvedAt(new Date())
            .requestReason(request.getReason())
            .status(CertificateStatus.APPROVED)
            .isActive(true)
            
            .certificateRequest(request)
            .build();
        
        certificate = certificateRepository.save(certificate);
        request.setCertificate(certificate);
        
        requestRepository.save(request);
        return true;
    }
    
    /**
     * Rejet d'une demande par le chef de projet
     */
    @Transactional
    public void rejectCertificateRequest(String requestId, String comments) {
        CertificateRequest request = requestRepository.findById(requestId)
            .orElseThrow(() -> new IllegalArgumentException("Request not found"));

        
        
        // Vérifier que l'utilisateur est bien le chef de projet
        if (!request.getModule().getProjet().getChef().getId().equals(securityUtils.getCurrentUserIdOrThrow())) {
            throw new SecurityException("Only project chef can reject certificate requests");
        }
        
        request.setStatus(RequestStatus.REJECTED);
        request.setReviewedBy(userDao.findById(securityUtils.getCurrentUserIdOrThrow())
            .orElseThrow(() -> new EntityNotFoundException("User not found")));
        request.setReviewedAt(new Date());
        request.setReviewComments(comments);
        
        requestRepository.save(request);
    }
    
    /**
     * Récupérer les demandes en attente pour un chef de projet
     */
    public List<CertificateRequestResponseDTO> getPendingRequestsForChef(String chefId) {



        return requestRepository.findPendingRequestsForChef(chefId).stream()
            .map(CertificateRequestResponseDTO::fromEntity)
            .toList();
    }
    
    /**
     * Récupérer les demandes en attente pour un encadrant
     */
    public List<CertificateRequestResponseDTO> getPendingRequestsForEncadrant(String encadrantId) {
        return requestRepository.findPendingRequestsByEncadrant(encadrantId).stream()
            .map(CertificateRequestResponseDTO::fromEntity).toList();
    }
    
    /**
     * Valider l'accès à un module pour un utilisateur
     */
    public boolean validateModuleAccess(String moduleId, String userId) {
        Date now = new Date();
        Optional<ModuleCertificate> certificate = certificateRepository
            .findActiveCertificateForUserAndModule(moduleId, userId, now);
        
        return certificate.isPresent() && certificate.get().isValid();
    }
    
    /**
     * Vérifier les permissions d'écriture
     */
    public boolean hasWritePermission(String moduleId, String userId) {
        Date now = new Date();
        Optional<ModuleCertificate> certificate = certificateRepository
            .findActiveCertificateForUserAndModule(moduleId, userId, now);
        
        return certificate.isPresent() && 
                certificate.get().isValid() &&
                // CORRECTION : Vérification de nullité
                certificate.get().getPermissions() != null &&
                !certificate.get().getPermissions().equals(CertificatePermission.READ_ONLY);
    }
    
    /**
     * Vérifier les permissions complètes
     */
    public boolean hasFullAccess(String moduleId, String userId) {

        System.out.println("checking full access for user " + userId + " on module " + moduleId);

        Date now = new Date();
        Optional<ModuleCertificate> certificate = certificateRepository
            .findActiveCertificateForUserAndModule(moduleId, userId, now);

        System.out.println(certificate.isPresent() + " => " + (certificate.isPresent() ? certificate.get().isValid() : "nope"));
        
        boolean certificat = certificate.isPresent() && 
                certificate.get().isValid() &&
                // CORRECTION : Ajout de la vérification de nullité
                certificate.get().getPermissions() != null &&
                certificate.get().getPermissions().equals(CertificatePermission.FULL_ACCESS);

        System.out.println(certificat);
        return certificat;
    }
    
    /**
     * Récupérer les modules accessibles pour un utilisateur
     */
    public List<Modules> getAccessibleModules(String userId) {
        Date now = new Date();
        return certificateRepository.findAccessibleModulesForUser(userId, now);
    }
    
    /**
     * Récupérer les certificats actifs d'un utilisateur
     */
    public List<ModuleCertificateDTO> getActiveCertificates(String userId) {
        Date now = new Date();
        return certificateRepository.findActiveCertificatesForUser(userId, now).stream()
            .map(ModuleCertificateDTO::fromEntity)
            .toList();
    }

    /**
     * Vérifier si un module a un certificat pour l'utilisateur connecté
     */
    public boolean hasModuleCertificate(String moduleId, String userId) {
        Date now = new Date();
        Optional<ModuleCertificate> certificate = certificateRepository
            .findActiveCertificateForUserAndModule(moduleId, userId, now);
        return certificate.isPresent();
    }

    /**
     * Récupérer le statut du certificat pour un module
     */
    public ModuleCertificateDTO getModuleCertificateStatus(String moduleId, String userId) {
        Date now = new Date();
        Optional<ModuleCertificate> certificate = certificateRepository
            .findActiveCertificateForUserAndModule(moduleId, userId, now);
        
        if (certificate.isPresent()) {
            return ModuleCertificateDTO.fromEntity(certificate.get());
        }
        return null; // Pas de certificat
    }

    /**
     * Vérifier si l'utilisateur peut demander un certificat pour ce module
     */
    public boolean canRequestCertificateForModule(String moduleId, String userId) {
        // Vérifier que le module existe et que l'utilisateur en est l'encadrant
        Optional<Modules> module = modulesDao.findByIdAndEncadrantId(moduleId, userId);
        if (module.isEmpty()) {
            return false;
        }

        // Vérifier que le projet a un chef
        if (module.get().getProjet() == null || module.get().getProjet().getChef() == null) {
            return false;
        }

        // Vérifier qu'il n'y a pas de demande en cours
        Optional<CertificateRequest> existingRequest = requestRepository
            .findByModuleIdAndEncadrantIdAndStatus(moduleId, userId, RequestStatus.PENDING);
        
        if (existingRequest.isPresent()) {
            return false;
        }

        // Vérifier qu'il n'y a pas de certificat valide
        Date now = new Date();
        Optional<ModuleCertificate> existingCertificate = certificateRepository
            .findActiveCertificateForUserAndModule(moduleId, userId, now);
        
        return existingCertificate.isEmpty();
    }

    /**
     * Récupérer les informations complètes de gestion de certificat pour un utilisateur
     */
    public List<UserCertificateManagementDTO> getUserCertificateManagement(String userId) {
        Date now = new Date();
        List<ModuleCertificate> certificates = certificateRepository.findActiveCertificatesForUser(userId, now);
        
        return certificates.stream()
                 .map(this::enhanceWithManagementInfo)
                 .collect(Collectors.toList());
    }

    /**
     * Récupérer les informations de gestion de certificat pour un module spécifique
     */
    public UserCertificateManagementDTO getModuleCertificateManagement(String moduleId, String userId) {
        Date now = new Date();
        Optional<ModuleCertificate> certificate = certificateRepository
            .findActiveCertificateForUserAndModule(moduleId, userId, now);
        
        if (certificate.isPresent()) {
            return enhanceWithManagementInfo(certificate.get());
        }
        
        // Si pas de certificat, créer un DTO avec les informations de base du module
        Optional<Modules> module = modulesDao.findByIdAndEncadrantId(moduleId, userId);
        if (module.isPresent()) {
            return createBasicManagementDTO(module.get(), userId);
        }
        
        return null;
    }

    /**
     * Récupérer tous les modules avec leur statut de certificat pour l'utilisateur
     */
    public List<UserCertificateManagementDTO> getAllModulesWithCertificateManagement(String userId) {
        List<Modules> userModules = modulesDao.findByEncadrantId(userId);
        Date now = new Date();
        
        return userModules.stream()
                 .map(module -> {
                     Optional<ModuleCertificate> certificate = certificateRepository
                         .findActiveCertificateForUserAndModule(module.getId(), userId, now);
                     
                     if (certificate.isPresent()) {
                         return enhanceWithManagementInfo(certificate.get());
                     } else {
                         return createBasicManagementDTO(module, userId);
                     }
                 })
                 .collect(Collectors.toList());
    }

    /**
     * Enrichir un certificat avec les informations de gestion
     */
    private UserCertificateManagementDTO enhanceWithManagementInfo(ModuleCertificate certificate) {
        UserCertificateManagementDTO dto = UserCertificateManagementDTO.fromModuleCertificate(certificate);
        String userId = certificate.getEncadrant().getId();
        String moduleId = certificate.getModule().getId();
        
        // Enrichir avec les capacités
        dto.setCanRequestCertificate(false); // Déjà un certificat
        dto.setCanRenewCertificate(dto.isExpiringSoon() || dto.isExpired());
        dto.setCanModifyModule(hasWritePermission(moduleId, userId));
        dto.setCanDeleteModule(hasFullAccess(moduleId, userId));
        
        // Vérifier les demandes en cours
        Optional<CertificateRequest> pendingRequest = requestRepository
            .findByModuleIdAndEncadrantIdAndStatus(moduleId, userId, RequestStatus.PENDING);
        
        if (pendingRequest.isPresent()) {
            dto.setHasPendingRequest(true);
            dto.setPendingRequestId(pendingRequest.get().getId());
            dto.setPendingRequestDate(pendingRequest.get().getRequestedAt());
            dto.setRequestedPermission(pendingRequest.get().getRequestedPermission());
        } else {
            dto.setHasPendingRequest(false);
        }
        
        // Ajouter des alertes et messages
        List<String> warnings = new ArrayList<>();
        List<String> messages = new ArrayList<>();
        
        if (dto.isExpiringSoon()) {
            warnings.add("Votre certificat expire dans " + dto.getDaysUntilExpiration() + " jour(s)");
            dto.setActionRequired("Renouveler le certificat");
        }
        
        if (dto.isExpired()) {
            warnings.add("Votre certificat a expiré");
            dto.setActionRequired("Demander un nouveau certificat");
        }
        
        if (!dto.getHasChefDepartement()) {
            messages.add("Aucun chef de département assigné au projet. Vous ne pouvez pas demander de certificat.");
        }
        
        dto.setWarnings(warnings);
        dto.setMessages(messages);
        
        return dto;
    }

    /**
     * Créer un DTO de base pour un module sans certificat
     */
    private UserCertificateManagementDTO createBasicManagementDTO(Modules module, String userId) {
        UserCertificateManagementDTO dto = UserCertificateManagementDTO.builder()
                 .moduleId(module.getId())
                 .moduleName(module.getName())
                 .moduleDescription(module.getDescription())
                 .moduleStartDate(module.getStart_date())
                 .moduleEndDate(module.getEnd_date())
                 .moduleNote(module.getNote_mo())
                 .isModuleActive(module.getStart_date() != null && module.getEnd_date() != null &&
                                new Date().after(module.getStart_date()) && new Date().before(module.getEnd_date()))
                 .build();
        
        // Informations sur l'encadrant
        if (module.getEncadrant() != null) {
            dto.setEncadrantId(module.getEncadrant().getId());
            dto.setEncadrantName(module.getEncadrant().getNom() + " " + module.getEncadrant().getPrenom());
            dto.setEncadrantEmail(module.getEncadrant().getEmail());
            dto.setModuleResponsable(module.getEncadrant().getNom() + " " + module.getEncadrant().getPrenom());
        }
        
        // Informations sur le projet et chef
        if (module.getProjet() != null) {
            dto.setProjectId(module.getProjet().getProjectID());
            dto.setProjectName(module.getProjet().getName());
            
            if (module.getProjet().getChef() != null) {
                dto.setHasChefDepartement(true);
                dto.setChefDepartementId(module.getProjet().getChef().getId());
                dto.setChefDepartementName(module.getProjet().getChef().getNom() + " " + 
                                             module.getProjet().getChef().getPrenom());
                dto.setChefDepartementEmail(module.getProjet().getChef().getEmail());
            } else {
                dto.setHasChefDepartement(false);
                dto.setChefDepartementName("Aucun chef assigné");
            }
        }
        
        // Capacités
        dto.setCanRequestCertificate(canRequestCertificateForModule(module.getId(), userId));
        dto.setCanRenewCertificate(false);
        dto.setCanModifyModule(false);
        dto.setCanDeleteModule(false);
        dto.setHasReadAccess(false);
        dto.setHasWriteAccess(false);
        dto.setHasFullAccess(false);
        
        // Vérifier les demandes en cours
        Optional<CertificateRequest> pendingRequest = requestRepository
            .findByModuleIdAndEncadrantIdAndStatus(module.getId(), userId, RequestStatus.PENDING);
        
        if (pendingRequest.isPresent()) {
            dto.setHasPendingRequest(true);
            dto.setPendingRequestId(pendingRequest.get().getId());
            dto.setPendingRequestDate(pendingRequest.get().getRequestedAt());
            dto.setRequestedPermission(pendingRequest.get().getRequestedPermission());
        } else {
            dto.setHasPendingRequest(false);
        }
        
        // Messages
        List<String> messages = new ArrayList<>();
        if (!dto.getHasChefDepartement()) {
            messages.add("Aucun chef de département assigné. Vous ne pouvez pas demander de certificat.");
            dto.setActionRequired("Contactez l'administrateur pour assigner un chef de projet");
        } else if (dto.getCanRequestCertificate()) {
            messages.add("Vous pouvez demander un certificat pour ce module.");
            dto.setActionRequired("Demander un certificat");
        }
        
        dto.setMessages(messages);
        
        return dto;
    }
    
    private boolean isModuleActive(Modules module) {
        return 
                module.getProjet() != null && 
                new Date().after(module.getProjet().getStart_date()) &&
                new Date().before(module.getProjet().getEnd_date());
    }
    
    private Date calculateExpirationDate(int duration, TimeUnit timeUnit) {
        long millis = timeUnit.toMillis(duration);
        return new Date(System.currentTimeMillis() + millis);
    }
    
    private String generateSecureToken() {
        return UUID.randomUUID().toString() + "-" + System.currentTimeMillis();
    }
}