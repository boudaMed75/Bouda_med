package bouda.med.company.controller.User;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;


import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import bouda.med.company.DTO.certificat.CertificateRequestResponseDTO;
import bouda.med.company.DTO.certificat.ModuleCertificateDTO;
import bouda.med.company.DTO.certificat.UserCertificateManagementDTO;
import bouda.med.company.models.CertificatePermission;
import bouda.med.company.models.CertificateRequest;
import bouda.med.company.models.ModuleCertificate;

import bouda.med.company.security.SecurityUtils;
import bouda.med.company.services.certificat.CertificateService;
import bouda.med.company.user.User;

import java.util.concurrent.TimeUnit;
import java.util.List;

@RestController
@RequestMapping("/api/v1/certificates")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER')")
public class CertificateRequestController {
    
    private final CertificateService certificateService;
    private final SecurityUtils securityUtils;

    
    // Demande d'accès à un module
    @PostMapping("/request")
    public ResponseEntity<?> requestModuleAccess(
            @RequestBody CertificateRequestDTO requestDTO
) {
        
        try {
           
            CertificateRequest request = certificateService.requestModuleAccess(
                requestDTO.getModuleId(),
                requestDTO.getReason(), 
                requestDTO.getPermission(), 
                requestDTO.getDuration(), 
                TimeUnit.DAYS);
            
            return ResponseEntity.ok(request);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    // Approbation d'une demande par le chef de projet
    @PostMapping("/requests/{requestId}/approve")
    public ResponseEntity<?> approveRequest(
            @PathVariable String requestId,
            @RequestBody CertificateApprovalDTO approvalDTO) {
        
        try {
            boolean certificate = certificateService.approveCertificateRequest(
                requestId, 
 
                approvalDTO.getFinalPermission(), 
                approvalDTO.getDuration(), 
                TimeUnit.DAYS);
            
            return ResponseEntity.ok(certificate);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    // Rejet d'une demande par le chef de projet
    @PostMapping("/requests/{requestId}/reject")
    public ResponseEntity<?> rejectRequest(
            @PathVariable String requestId,
            @RequestBody RejectionDTO rejectionDTO
           ) {
        
        try {
            certificateService.rejectCertificateRequest(
                requestId, 
      
                rejectionDTO.getComments());
            
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    // Récupérer les demandes en attente pour le chef de projet connecté
    @GetMapping("/requests/pending")
    public ResponseEntity<List<CertificateRequestResponseDTO>> getPendingRequestsForChef(@AuthenticationPrincipal User chef) {
        List<CertificateRequestResponseDTO> requests = certificateService.getPendingRequestsForChef(chef.getId());
        return ResponseEntity.ok(requests);
    }
    
    // Récupérer les demandes en attente pour l'encadrant connecté
    @GetMapping("/my-requests/pending")
    public ResponseEntity<List<CertificateRequestResponseDTO>> getMyPendingRequests(@AuthenticationPrincipal User encadrant) {
        List<CertificateRequestResponseDTO> requests = certificateService.getPendingRequestsForEncadrant(encadrant.getId());
        return ResponseEntity.ok(requests);
    }
    
    // Récupérer les certificats actifs de l'utilisateur connecté
    @GetMapping("/my-certificates")
    public ResponseEntity<List<ModuleCertificateDTO>> getMyCertificates(@AuthenticationPrincipal User user) {
        List<ModuleCertificateDTO> certificates = certificateService.getActiveCertificates(user.getId());
        return ResponseEntity.ok(certificates);
    }

    // Vérifier si un module a un certificat
    @GetMapping("/module/{moduleId}/has-certificate")
    public ResponseEntity<Boolean> hasModuleCertificate(@PathVariable String moduleId) {
        String userId = securityUtils.getCurrentUserIdOrThrow();
        boolean hasCertificate = certificateService.hasModuleCertificate(moduleId, userId);
        return ResponseEntity.ok(hasCertificate);
    }

    // Récupérer le statut du certificat pour un module
    @GetMapping("/module/{moduleId}/certificate-status")
    public ResponseEntity<ModuleCertificateDTO> getModuleCertificateStatus(@PathVariable String moduleId) {
        String userId = securityUtils.getCurrentUserIdOrThrow();
        ModuleCertificateDTO certificateStatus = certificateService.getModuleCertificateStatus(moduleId, userId);
        
        if (certificateStatus != null) {
            return ResponseEntity.ok(certificateStatus);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // Vérifier si l'utilisateur peut demander un certificat pour un module
    @GetMapping("/module/{moduleId}/can-request")
    public ResponseEntity<Boolean> canRequestCertificate(@PathVariable String moduleId) {
        String userId = securityUtils.getCurrentUserIdOrThrow();
        boolean canRequest = certificateService.canRequestCertificateForModule(moduleId, userId);
        return ResponseEntity.ok(canRequest);
    }

    // Récupérer les informations complètes d'un module avec son statut de certificat
    @GetMapping("/module/{moduleId}/complete-info")
    public ResponseEntity<ModuleCertificateInfoResponseDTO> getModuleCompleteInfo(@PathVariable String moduleId) {
        try {
            String userId = securityUtils.getCurrentUserIdOrThrow();
            
            ModuleCertificateDTO certificateStatus = certificateService.getModuleCertificateStatus(moduleId, userId);
            boolean canRequest = certificateService.canRequestCertificateForModule(moduleId, userId);
            boolean hasCertificate = certificateService.hasModuleCertificate(moduleId, userId);
            
            ModuleCertificateInfoResponseDTO response = ModuleCertificateInfoResponseDTO.builder()
                .moduleId(moduleId)
                .hasCertificate(hasCertificate)
                .canRequestCertificate(canRequest)
                .certificateInfo(certificateStatus)
                .build();
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // Nouveaux endpoints pour la gestion complète des certificats utilisateur
    
    @GetMapping("/my-certificate-management")
    public ResponseEntity<List<UserCertificateManagementDTO>> getMyCertificateManagement() {
        String userId = securityUtils.getCurrentUserIdOrThrow();
        List<UserCertificateManagementDTO> managementInfo = certificateService.getUserCertificateManagement(userId);
        return ResponseEntity.ok(managementInfo);
    }

    @GetMapping("/module/{moduleId}/management")
    public ResponseEntity<UserCertificateManagementDTO> getModuleCertificateManagement(@PathVariable String moduleId) {
        try {
            String userId = securityUtils.getCurrentUserIdOrThrow();
            UserCertificateManagementDTO managementInfo = certificateService.getModuleCertificateManagement(moduleId, userId);
            
            if (managementInfo != null) {
                return ResponseEntity.ok(managementInfo);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/all-modules-management")
    public ResponseEntity<List<UserCertificateManagementDTO>> getAllModulesWithCertificateManagement() {
        String userId = securityUtils.getCurrentUserIdOrThrow();
        List<UserCertificateManagementDTO> managementInfo = certificateService.getAllModulesWithCertificateManagement(userId);
        return ResponseEntity.ok(managementInfo);
    }

    @GetMapping("/dashboard")
    public ResponseEntity<CertificateDashboardDTO> getCertificateDashboard() {
        try {
            String userId = securityUtils.getCurrentUserIdOrThrow();
            List<UserCertificateManagementDTO> allModules = certificateService.getAllModulesWithCertificateManagement(userId);
            
            // Calculer les statistiques
            long totalModules = allModules.size();
            long modulesWithCertificates = allModules.stream().filter(m -> m.getCertificateId() != null).count();
            long expiringSoon = allModules.stream().filter(UserCertificateManagementDTO::isExpiringSoon).count();
            long expired = allModules.stream().filter(UserCertificateManagementDTO::isExpired).count();
            long pendingRequests = allModules.stream().filter(UserCertificateManagementDTO::getHasPendingRequest).count();
            long modulesWithoutChef = allModules.stream().filter(m -> !m.getHasChefDepartement()).count();
            
            CertificateDashboardDTO dashboard = CertificateDashboardDTO.builder()
                .totalModules(totalModules)
                .modulesWithCertificates(modulesWithCertificates)
                .modulesWithoutCertificates(totalModules - modulesWithCertificates)
                .certificatesExpiringSoon(expiringSoon)
                .expiredCertificates(expired)
                .pendingRequests(pendingRequests)
                .modulesWithoutChef(modulesWithoutChef)
                .modules(allModules)
                .build();
            
            return ResponseEntity.ok(dashboard);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}

// DTO classes
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
class CertificateRequestDTO {

    private String moduleId;
    private String reason;
    private CertificatePermission permission;
    private int duration;
    // getters and setters
}


@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder

class CertificateApprovalDTO {
    private CertificatePermission finalPermission;
    private int duration;
    // getters and setters
}



@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
class RejectionDTO {
    private String comments;
    // getters and setters
}

// DTO pour les informations complètes d'un module avec certificat
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
class ModuleCertificateInfoResponseDTO {
    private String moduleId;
    private Boolean hasCertificate;
    private Boolean canRequestCertificate;
    private ModuleCertificateDTO certificateInfo;
    private String message; // Message d'information pour l'utilisateur
}

// DTO pour le tableau de bord des certificats
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
class CertificateDashboardDTO {
    private Long totalModules;
    private Long modulesWithCertificates;
    private Long modulesWithoutCertificates;
    private Long certificatesExpiringSoon;
    private Long expiredCertificates;
    private Long pendingRequests;
    private Long modulesWithoutChef;
    private List<UserCertificateManagementDTO> modules;
}