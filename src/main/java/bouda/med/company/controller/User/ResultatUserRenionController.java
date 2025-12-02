package bouda.med.company.controller.User;

import bouda.med.company.DTO.ResultatRenion.ProposerResultatReqDto;
import bouda.med.company.DTO.ResultatRenion.ResultatRenionResDto;
import bouda.med.company.encadrantsServices.resultatRenionServices.ResultatRenionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/user/resultat-renion")
@PreAuthorize("hasRole('USER')")
@RequiredArgsConstructor
public class ResultatUserRenionController {

    private final ResultatRenionService resultatRenionService;

    @PostMapping
    public ResponseEntity<ResultatRenionResDto> createResultatRenion(@RequestBody ProposerResultatReqDto dto) {
        return ResponseEntity.ok(resultatRenionService.createResultatRenion(dto));
    }

    @GetMapping
    public ResponseEntity<List<ResultatRenionResDto>> getAllResultatRenions() {
        return ResponseEntity.ok(resultatRenionService.getAll());
    }

    @GetMapping("/demande/{demandeId}")
    public ResponseEntity<List<ResultatRenionResDto>> getResultatRenionsByDemandeId(@PathVariable String demandeId) {
        return ResponseEntity.ok(resultatRenionService.getByDemandeEn(demandeId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResultatRenionResDto> getResultatRenionById(@PathVariable String id) {
        return ResponseEntity.ok(resultatRenionService.getById(id));
    }

    @PatchMapping("/{id}/title-description")
    public ResponseEntity<ResultatRenionResDto> updateTitleAndDescription(
            @PathVariable String id,
            @RequestParam String title,
            @RequestParam String description) {
        return ResponseEntity.ok(resultatRenionService.updateTitleAndDescription(id, title, description));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ResultatRenionResDto> updateResultatRenion(
            @PathVariable String id,
            @RequestBody ResultatRenionResDto dto) {
        return ResponseEntity.ok(resultatRenionService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteResultatRenion(@PathVariable String id) {
        resultatRenionService.delete(id);
        return ResponseEntity.noContent().build();
    }
}