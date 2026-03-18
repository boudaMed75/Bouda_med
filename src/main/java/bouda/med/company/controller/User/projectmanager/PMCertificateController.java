package bouda.med.company.controller.User.projectmanager;

import bouda.med.company.DTO.certificat.CertificateRequestResponseDTO;
import bouda.med.company.DTO.certificat.ModuleCertificateDTO;
import bouda.med.company.managerServices.certificat.PMCertificateService;
import bouda.med.company.models.CertificatePermission;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api/v1/user/projectmanager/certificates")
@PreAuthorize("isAuthenticated()")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Chef de Projet - Certificats", description = "API de gestion des certificats et des demandes pour le Chef de Projet")
public class PMCertificateController {

    private final PMCertificateService pmCertificateService;

    @Operation(summary = "Lister les demandes en attente", description = "Retourne la liste des demandes de certificat en attente pour les projets du chef connecté.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste récupérée avec succès")
    })
    @GetMapping("/requests/pending")
    public ResponseEntity<?> getPendingRequests() {
        try {
            return ResponseEntity.ok(pmCertificateService.getPendingRequestsForChef());
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Approuver une demande", description = "Approuve une demande de certificat, génère le certificat et l'assigne à l'encadrant.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Demande approuvée avec succès", content = @Content(schema = @Schema(implementation = ModuleCertificateDTO.class))),
            @ApiResponse(responseCode = "400", description = "Requête invalide ou accès non autorisé")
    })
    @PostMapping("/requests/{requestId}/approve")
    public ResponseEntity<?> approveRequest(
            @Parameter(description = "ID de la demande") @PathVariable String requestId,
            @Parameter(description = "Permission finale accordée (READ_ONLY, READ_WRITE, FULL_ACCESS)") @RequestParam CertificatePermission permission,
            @Parameter(description = "Durée de validité") @RequestParam int duration,
            @Parameter(description = "Unité de temps (ex: DAYS, HOURS)") @RequestParam TimeUnit timeUnit) {
        try {
            return ResponseEntity.ok(pmCertificateService.approveRequest(requestId, permission, duration, timeUnit));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Refuser une demande", description = "Refuse une demande de certificat.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Demande refusée avec succès", content = @Content(schema = @Schema(implementation = CertificateRequestResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Requête invalide ou accès non autorisé")
    })
    @PostMapping("/requests/{requestId}/reject")
    public ResponseEntity<?> rejectRequest(
            @Parameter(description = "ID de la demande") @PathVariable String requestId,
            @Parameter(description = "Motif de refus") @RequestParam String comments) {
        try {
            return ResponseEntity.ok(pmCertificateService.rejectRequest(requestId, comments));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Lister les certificats actifs", description = "Retourne la liste de tous les certificats actifs pour les projets du chef connecté.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste récupérée avec succès")
    })
    @GetMapping("/active")
    public ResponseEntity<?> getActiveCertificates() {
        try {
            return ResponseEntity.ok(pmCertificateService.getActiveCertificatesForChef());
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Révoquer un certificat", description = "Révoque un certificat existant.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Certificat révoqué avec succès", content = @Content(schema = @Schema(implementation = ModuleCertificateDTO.class))),
            @ApiResponse(responseCode = "400", description = "Requête invalide ou accès non autorisé")
    })
    @PostMapping("/{certificateId}/revoke")
    public ResponseEntity<?> revokeCertificate(
            @Parameter(description = "ID du certificat") @PathVariable String certificateId,
            @Parameter(description = "Raison de la révocation") @RequestParam String reason) {
        try {
            return ResponseEntity.ok(pmCertificateService.revokeCertificate(certificateId, reason));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    private ResponseEntity<?> handleException(Exception e) {
        if (e instanceof SecurityException || e instanceof IllegalStateException) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "BAD_REQUEST", "message", e.getMessage()));
        }
        log.error("Erreur inattendue", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "INTERNAL_ERROR", "message", "Erreur serveur inattendue : " + e.getMessage()));
    }
}
