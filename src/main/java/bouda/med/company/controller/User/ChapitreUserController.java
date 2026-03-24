package bouda.med.company.controller.User;

import bouda.med.company.DTO.chapitre.AjouterChapitreDto;
import bouda.med.company.DTO.chapitre.ChapitreResDto;
import bouda.med.company.encadrantsServices.chapitreService.ChapitreUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/user/chapitres")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER')")
@Tag(name = "Gestion des chapitres", description = "Endpoints pour la gestion des chapitres")
@SecurityRequirement(name = "bearerAuth")
public class ChapitreUserController {

    private final ChapitreUserService chapitreService;

    @PostMapping
    @Operation(summary = "Créer un nouveau chapitre")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<ChapitreResDto> createChapitre(@RequestBody AjouterChapitreDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(chapitreService.createChapitre(dto));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Récupérer un chapitre par son ID")
    public ResponseEntity<ChapitreResDto> getChapitreById(@PathVariable String id) {
        return ResponseEntity.ok(chapitreService.getChapitreById(id));
    }

    @GetMapping("/sous-module/{sousModuleId}")
    @Operation(summary = "Récupérer les chapitres d'un sous-module")
    public ResponseEntity<List<ChapitreResDto>> getChapitresBySousModule(
            @PathVariable String sousModuleId) {
        return ResponseEntity.ok(chapitreService.getChapitresBySousModule(sousModuleId));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Mettre à jour un chapitre")
    public ResponseEntity<ChapitreResDto> updateChapitre(
            @PathVariable String id,
            @RequestBody AjouterChapitreDto dto) {
        return ResponseEntity.ok(chapitreService.updateChapitre(id, dto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un chapitre")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ResponseEntity<Void> deleteChapitre(@PathVariable String id) {
        chapitreService.deleteChapitre(id);
        return ResponseEntity.noContent().build();
    }
}
