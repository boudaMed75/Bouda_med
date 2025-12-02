package bouda.med.company.controller.Admin;

import bouda.med.company.DTO.MecanismSuivre.AjouterMecanismSuivreReqDto;
import bouda.med.company.DTO.MecanismSuivre.MecanismSuivreResDto;
import bouda.med.company.services.mecanismSuivreService.MecanismSuivreService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/mecanism-suivre")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class MecanismSuivreController {

    private final MecanismSuivreService mecanismSuivreService;

    @PostMapping
    public ResponseEntity<MecanismSuivreResDto> createMecanismSuivre(@RequestBody AjouterMecanismSuivreReqDto mecanismSuivreDto) {
        MecanismSuivreResDto createdMecanismSuivre = mecanismSuivreService.createMecanismSuivre(mecanismSuivreDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdMecanismSuivre);
    }

    @GetMapping
    public ResponseEntity<List<MecanismSuivreResDto>> getAllMecanismSuivres() {
        List<MecanismSuivreResDto> mecanismSuivres = mecanismSuivreService.getAllMecanismSuivres();
        return ResponseEntity.ok(mecanismSuivres);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MecanismSuivreResDto> getMecanismSuivreById(@PathVariable String id) {
        MecanismSuivreResDto mecanismSuivre = mecanismSuivreService.getMecanismSuivreById(id);
        return ResponseEntity.ok(mecanismSuivre);
    }

    @GetMapping("/by-resultat/{resultatRenionId}")
    public ResponseEntity<List<MecanismSuivreResDto>> getMecanismSuivresByResultatRenion(@PathVariable String resultatRenionId) {
        List<MecanismSuivreResDto> mecanismSuivres = mecanismSuivreService.getMecanismSuivresByResultatRenion(resultatRenionId);
        return ResponseEntity.ok(mecanismSuivres);
    }

    @PutMapping("/{id}")
    public ResponseEntity<MecanismSuivreResDto> updateMecanismSuivre(
            @PathVariable String id,
            @RequestBody AjouterMecanismSuivreReqDto mecanismSuivreDto) {
        MecanismSuivreResDto updatedMecanismSuivre = mecanismSuivreService.updateMecanismSuivre(id, mecanismSuivreDto);
        return ResponseEntity.ok(updatedMecanismSuivre);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMecanismSuivre(@PathVariable String id) {
        mecanismSuivreService.deleteMecanismSuivre(id);
        return ResponseEntity.noContent().build();
    }
}
