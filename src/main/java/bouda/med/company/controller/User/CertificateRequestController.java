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