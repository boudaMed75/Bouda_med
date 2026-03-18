package bouda.med.company.controller.User.projectmanager;

import bouda.med.company.DTO.periode.*;
import bouda.med.company.managerServices.periodes.PMPeriodeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/pm/periode")
@PreAuthorize("hasRole('PROJECT_MANAGER')")
@RequiredArgsConstructor
@Tag(name = "Gestion des Périodes (PM)", description = "API pour les chefs de projet gérant les périodes d'examens et de préparations de leurs projets.")
public class PMPeriodeController {

    private final PMPeriodeService pmPeriodeService;

    // ========================================================================
    // EXAMENS
    // ========================================================================

    @PostMapping("/examen/projet/{projetId}")
    @Operation(summary = "Ajouter une période d'examen", description = "Crée une période d'examen (Contrôle ou Final) liée à un projet géré par le PM.")
    @ApiResponse(responseCode = "201", description = "Période créée avec succès", content = @Content(schema = @Schema(implementation = PeriodeExamenResDto.class)))
    public ResponseEntity<PeriodeExamenResDto> ajouterExamen(
            @PathVariable String projetId,
            @RequestBody PeriodeExamenReqDto dto) {
        return new ResponseEntity<>(pmPeriodeService.ajouterPeriodeExamen(projetId, dto), HttpStatus.CREATED);
    }

    @PutMapping("/examen/{id}")
    @Operation(summary = "Modifier une période d'examen")
    @ApiResponse(responseCode = "200", description = "Période mise à jour", content = @Content(schema = @Schema(implementation = PeriodeExamenResDto.class)))
    public ResponseEntity<PeriodeExamenResDto> modifierExamen(
            @PathVariable String id,
            @RequestBody PeriodeExamenReqDto dto) {
        return ResponseEntity.ok(pmPeriodeService.modifierPeriodeExamen(id, dto));
    }

    @DeleteMapping("/examen/{id}")
    @Operation(summary = "Supprimer une période d'examen")
    public ResponseEntity<Void> supprimerExamen(@PathVariable String id) {
        pmPeriodeService.supprimerPeriodeExamen(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/examen/projet/{projetId}")
    @Operation(summary = "Lister les périodes d'examen d'un projet")
    public ResponseEntity<List<PeriodeExamenResDto>> getExamens(@PathVariable String projetId) {
        return ResponseEntity.ok(pmPeriodeService.getExamensByProjet(projetId));
    }

    // ========================================================================
    // PREPARATIONS (REVISIONS)
    // ========================================================================

    @PostMapping("/preparation/projet/{projetId}")
    @Operation(summary = "Ajouter une période de préparation", description = "Crée une semaine de révisions liée à un projet géré par le PM.")
    @ApiResponse(responseCode = "201", description = "Période créée avec succès", content = @Content(schema = @Schema(implementation = PeriodePreparationResDto.class)))
    public ResponseEntity<PeriodePreparationResDto> ajouterPrepa(
            @PathVariable String projetId,
            @RequestBody PeriodePreparationReqDto dto) {
        return new ResponseEntity<>(pmPeriodeService.ajouterPeriodePreparation(projetId, dto), HttpStatus.CREATED);
    }

    @PutMapping("/preparation/{id}")
    @Operation(summary = "Modifier une période de préparation")
    @ApiResponse(responseCode = "200", description = "Période mise à jour", content = @Content(schema = @Schema(implementation = PeriodePreparationResDto.class)))
    public ResponseEntity<PeriodePreparationResDto> modifierPrepa(
            @PathVariable String id,
            @RequestBody PeriodePreparationReqDto dto) {
        return ResponseEntity.ok(pmPeriodeService.modifierPeriodePreparation(id, dto));
    }

    @DeleteMapping("/preparation/{id}")
    @Operation(summary = "Supprimer une période de préparation")
    public ResponseEntity<Void> supprimerPrepa(@PathVariable String id) {
        pmPeriodeService.supprimerPeriodePreparation(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/preparation/projet/{projetId}")
    @Operation(summary = "Lister les périodes de préparation d'un projet")
    public ResponseEntity<List<PeriodePreparationResDto>> getPrepas(@PathVariable String projetId) {
        return ResponseEntity.ok(pmPeriodeService.getPreparationsByProjet(projetId));
    }
}
