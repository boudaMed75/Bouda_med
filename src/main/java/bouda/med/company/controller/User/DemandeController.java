package bouda.med.company.controller.User;


import bouda.med.company.DTO.ResultatRenion.DemandeEncadrantsDetaills;
import bouda.med.company.DTO.encadrantDemandeDto.DemandeRequestDTO;
import bouda.med.company.DTO.encadrantDemandeDto.DemandeResponseDTO;
import bouda.med.company.encadrantsServices.demande.DemandeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/user/demande")
@PreAuthorize("hasRole('USER')")
@RequiredArgsConstructor
public class DemandeController {

    private final DemandeService demandeService;

    @PostMapping
    public ResponseEntity<DemandeResponseDTO> createDemande(@RequestBody DemandeRequestDTO demandeDTO) {
        System.out.println(demandeDTO.getRenionId());
        System.out.println(demandeDTO.getTypeDemande());
        System.out.println(demandeDTO.getModuleId());
        System.out.println(demandeDTO.getTitre());
        System.out.println(demandeDTO.getDescription());
        
        return ResponseEntity.ok(demandeService.createDemande(demandeDTO));
    }

    @GetMapping
    public ResponseEntity<List<DemandeResponseDTO>> getAllDemandes() {
       
        return ResponseEntity.ok(demandeService.getAllDemandes());
    }


    @GetMapping("/{id}")
    public ResponseEntity<DemandeEncadrantsDetaills> getDemandeById(@PathVariable String id) {
        return ResponseEntity.ok(demandeService.getDemandeDetails(id));
    }

    @GetMapping("/renion/{renionId}")
    public ResponseEntity<List<DemandeResponseDTO>> getDemandesByRenionId(@
                        PathVariable String renionId) {
        return ResponseEntity.ok(demandeService.getByRenionId(renionId));
    }

    @GetMapping("/accepted")
    public ResponseEntity<List<DemandeResponseDTO>> getAcceptedDemandes() {
        return ResponseEntity.ok(demandeService.getAcceptedDemandes());
    }

    @PatchMapping("/{id}/accept")
    public ResponseEntity<DemandeResponseDTO> acceptDemande(@PathVariable String id) {
        return ResponseEntity.ok(demandeService.acceptDemande(id));
    }

    // Nouveaux endpoints pour l'utilisateur connecté
    
    @GetMapping("/my-demandes")
    public ResponseEntity<List<DemandeResponseDTO>> getMyDemandes() {
        return ResponseEntity.ok(demandeService.getAllDemandesByCurrentUser());
    }

    @GetMapping("/my-demandes/accepted")
    public ResponseEntity<List<DemandeResponseDTO>> getMyAcceptedDemandes() {
        return ResponseEntity.ok(demandeService.getAcceptedDemandesByCurrentUser());
    }

    @GetMapping("/my-demandes/rejected")
    public ResponseEntity<List<DemandeResponseDTO>> getMyRejectedDemandes() {
        return ResponseEntity.ok(demandeService.getRejectedDemandesByCurrentUser());
    }

    @GetMapping("/my-demandes/pending")
    public ResponseEntity<List<DemandeResponseDTO>> getMyPendingDemandes() {
        return ResponseEntity.ok(demandeService.getPendingDemandesByCurrentUser());
    }

    @GetMapping("/module/{moduleId}")
    public ResponseEntity<List<DemandeResponseDTO>> getDemandesByModule(@PathVariable String moduleId) {
        return ResponseEntity.ok(demandeService.getDemandesByModule(moduleId));
    }

    @GetMapping("/grouped-by-module")
    public ResponseEntity<Map<String, List<DemandeResponseDTO>>> getDemandesGroupedByModule() {
        return ResponseEntity.ok(demandeService.getDemandesGroupedByModule());
    }

    @GetMapping("/grouped-by-module-and-project")
    public ResponseEntity<Map<String, Map<String, List<DemandeResponseDTO>>>> getDemandesGroupedByModuleAndProject() {
        return ResponseEntity.ok(demandeService.getDemandesGroupedByModuleAndProject());
    }
}
