package bouda.med.company.controller.Admin;

import bouda.med.company.DTO.DemandeEn.AjouterDemandeReqDto;
import bouda.med.company.DTO.DemandeEn.DemandeResDto;
import bouda.med.company.DTO.DemandeEn.TraiterDemandeReqDto;
import bouda.med.company.services.DemandeEnService.DemandeEnService;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/demandes-en")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class DemandeEnController {

    private final DemandeEnService Service;

    @PostMapping
    public ResponseEntity<DemandeResDto> createDemande(@RequestBody AjouterDemandeReqDto demandeDto) {
        DemandeResDto createdDemande = Service.createDemande(demandeDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdDemande);
    }

    @PostMapping("/{id}/traiter")
    public ResponseEntity<DemandeResDto> traiterDemande(
            @PathVariable String id,
            @RequestBody TraiterDemandeReqDto traitementDto) {
        DemandeResDto processedDemande = Service.traiterDemande(id, traitementDto);
        return ResponseEntity.ok(processedDemande);
    }

    @GetMapping
    public ResponseEntity<List<DemandeResDto>> getAllDemandes() {
        List<DemandeResDto> demandes = Service.getAllDemandes();
        return ResponseEntity.ok(demandes);
    }

    @GetMapping("/en-attente")
    public ResponseEntity<List<DemandeResDto>> getDemandesEnAttente() {
        List<DemandeResDto> demandes = Service.getDemandesEnAttente();
        return ResponseEntity.ok(demandes);
    }

    @GetMapping("/by-renion/{renionId}")
    public ResponseEntity<List<DemandeResDto>> getDemandesByRenion(@PathVariable String renionId) {
        List<DemandeResDto> demandes = Service.getDemandesByRenion(renionId);
        return ResponseEntity.ok(demandes);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DemandeResDto> getDemandeById(@PathVariable String id) {
        DemandeResDto demande = Service.getDemandeById(id);
        return ResponseEntity.ok(demande);
    }
}
