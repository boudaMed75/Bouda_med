package bouda.med.company.services.certificat;

import bouda.med.company.DTO.certificat.CertificateRequestResponseDTO;
import bouda.med.company.DTO.certificat.ModuleCertificateDTO;
import bouda.med.company.dao.ModulesDao;
import bouda.med.company.exception.EntityNotFoundException;
import bouda.med.company.models.*;
import bouda.med.company.repositories.CertificateRequestRepository;
import bouda.med.company.repositories.ModuleCertificateRepository;
import bouda.med.company.security.SecurityUtils;
import bouda.med.company.user.User;
import bouda.med.company.user.UserDao;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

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