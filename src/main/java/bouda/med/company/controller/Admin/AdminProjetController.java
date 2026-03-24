package bouda.med.company.controller.Admin;


import bouda.med.company.DTO.projet.ProjetRequestDto;
import bouda.med.company.DTO.projet.ProjetResponseDto;
import bouda.med.company.services.ProjetService.ProjetService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/project")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminProjetController {

    private final ProjetService Service;

    @PostMapping
    public ResponseEntity<ProjetResponseDto> createProjet(
            @RequestBody ProjetRequestDto request) {
        return new ResponseEntity<>(
                Service.createProjet(request), 
                HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProjetResponseDto> updateProjet(
            @PathVariable String id,
            @RequestBody ProjetRequestDto request) {
        return ResponseEntity.ok(Service.updateProjet(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProjet(@PathVariable String id) {
        Service.deleteProjet(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProjetResponseDto> getProjetById(@PathVariable String id) {
        return ResponseEntity.ok(Service.getProjetById(id));
    }

    @GetMapping
    public ResponseEntity<List<ProjetResponseDto>> getAllProjets() {
        return ResponseEntity.ok(Service.getAllProjets());
    }

    @GetMapping("/chef/{chefId}")
    public ResponseEntity<List<ProjetResponseDto>> getProjetsByChefId(
            @PathVariable String chefId) {
        return ResponseEntity.ok(Service.getProjetsByChefId(chefId));
    }

    @GetMapping("/active/{isActive}")
    public ResponseEntity<List<ProjetResponseDto>> getActiveProjets(
            @PathVariable boolean isActive) {
        return ResponseEntity.ok(Service.getActiveProjets(isActive));
    }
}
