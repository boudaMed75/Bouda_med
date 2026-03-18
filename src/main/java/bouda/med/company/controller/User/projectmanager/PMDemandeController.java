package bouda.med.company.controller.User.projectmanager;

import bouda.med.company.DTO.ResultatRenion.DemandeEncadrantsDetaills;
import bouda.med.company.DTO.encadrantDemandeDto.DemandeResponseDTO;
import bouda.med.company.managerServices.demande_en.PMDemandeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/user/projectmanager/demandes")
@RequiredArgsConstructor
@Slf4j
@PreAuthorize("isAuthenticated()")
@Tag(name = "PM Demandes Controller", description = "API pour la gestion des demandes des encadrants par les chefs de projet")
public class PMDemandeController {

    private final PMDemandeService pmDemandeService;

    @GetMapping
    @Operation(summary = "Récupérer toutes les demandes", description = "Retourne toutes les demandes pour les projets gérés par le PM connecté")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste des demandes récupérée avec succès")
    })
    public ResponseEntity<List<DemandeResponseDTO>> getAllDemandes() {
        return ResponseEntity.ok(pmDemandeService.getAllDemandes());
    }

    @GetMapping("/accepted")
    @Operation(summary = "Récupérer les demandes acceptées", description = "Retourne les demandes approuvées pour les projets gérés par le PM connecté")
    public ResponseEntity<List<DemandeResponseDTO>> getAcceptedDemandes() {
        return ResponseEntity.ok(pmDemandeService.getAcceptedDemandes());
    }

    @GetMapping("/rejected")
    @Operation(summary = "Récupérer les demandes refusées", description = "Retourne les demandes refusées pour les projets gérés par le PM connecté")
    public ResponseEntity<List<DemandeResponseDTO>> getRejectedDemandes() {
        return ResponseEntity.ok(pmDemandeService.getRejectedDemandes());
    }

    @GetMapping("/pending")
    @Operation(summary = "Récupérer les demandes en attente", description = "Retourne les demandes en attente (non traitées) pour les projets gérés par le PM connecté")
    public ResponseEntity<List<DemandeResponseDTO>> getPendingDemandes() {
        return ResponseEntity.ok(pmDemandeService.getPendingDemandes());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtenir les détails d'une demande", description = "Retourne les informations détaillées d'une demande spécifique gérée par le PM")
    public ResponseEntity<DemandeEncadrantsDetaills> getDemandeById(@PathVariable String id) {
        return ResponseEntity.ok(pmDemandeService.getDemandeDetails(id));
    }

    @GetMapping("/renion/{renionId}")
    @Operation(summary = "Récupérer les demandes par réunion", description = "Retourne la liste des demandes liées à une réunion spécifique pour les projets du PM")
    public ResponseEntity<List<DemandeResponseDTO>> getDemandesByRenionId(@PathVariable String renionId) {
        return ResponseEntity.ok(pmDemandeService.getByRenionId(renionId));
    }

    @PatchMapping("/{id}/accept")
    @Operation(summary = "Accepter une demande", description = "Permet au chef de projet d'accepter une demande spécifique")
    public ResponseEntity<DemandeResponseDTO> acceptDemande(@PathVariable String id) {
        return ResponseEntity.ok(pmDemandeService.acceptDemande(id));
    }

    @PatchMapping("/{id}/reject")
    @Operation(summary = "Refuser une demande", description = "Permet au chef de projet de refuser une demande spécifique")
    public ResponseEntity<DemandeResponseDTO> rejectDemande(@PathVariable String id) {
        return ResponseEntity.ok(pmDemandeService.rejectDemande(id));
    }
}
