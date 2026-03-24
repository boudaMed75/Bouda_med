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

@RestController
@RequestMapping("/api/v1/user/demande")
@PreAuthorize("hasRole('USER')")
@RequiredArgsConstructor
public class DemandeController {

    private final DemandeService demandeService;

    @PostMapping
    public ResponseEntity<DemandeResponseDTO> createDemande(@RequestBody DemandeRequestDTO demandeDTO) {
        System.out.println(demandeDTO.getRenionId());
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
}
