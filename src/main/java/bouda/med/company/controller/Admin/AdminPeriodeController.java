package bouda.med.company.controller.Admin;

import bouda.med.company.DTO.periode.*;
import bouda.med.company.services.periodes.PeriodeService;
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
@RequestMapping("/api/v1/admin/periode")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
@Tag(name = "Gestion des Périodes (Admin)", description = "API pour gérer les périodes d'examens et de préparations associées aux projets.")
public class AdminPeriodeController {

    private final PeriodeService periodeService;

    // ========================================================================
    // EXAMENS
    // ========================================================================

    @PostMapping("/examen/projet/{projetId}")
    @Operation(summary = "Ajouter une période d'examen", description = "Crée une période d'examen (Contrôle ou Final) liée à un projet.")
    @ApiResponse(responseCode = "201", description = "Période créée avec succès", content = @Content(schema = @Schema(implementation = PeriodeExamenResDto.class)))
    public ResponseEntity<PeriodeExamenResDto> ajouterExamen(
            @PathVariable String projetId,
            @RequestBody PeriodeExamenReqDto dto) {
        return new ResponseEntity<>(periodeService.ajouterPeriodeExamen(projetId, dto), HttpStatus.CREATED);
    }

    @PutMapping("/examen/{id}")
    @Operation(summary = "Modifier une période d'examen")
    @ApiResponse(responseCode = "200", description = "Période mise à jour", content = @Content(schema = @Schema(implementation = PeriodeExamenResDto.class)))
    public ResponseEntity<PeriodeExamenResDto> modifierExamen(
            @PathVariable String id,
            @RequestBody PeriodeExamenReqDto dto) {
        return ResponseEntity.ok(periodeService.modifierPeriodeExamen(id, dto));
    }

    @DeleteMapping("/examen/{id}")
    @Operation(summary = "Supprimer une période d'examen")
    public ResponseEntity<Void> supprimerExamen(@PathVariable String id) {
        periodeService.supprimerPeriodeExamen(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/examen/projet/{projetId}")
    @Operation(summary = "Lister les périodes d'examen d'un projet")
    public ResponseEntity<List<PeriodeExamenResDto>> getExamens(@PathVariable String projetId) {
        return ResponseEntity.ok(periodeService.getExamensByProjet(projetId));
    }

    // ========================================================================
    // PREPARATIONS (REVISIONS)
    // ========================================================================

    @PostMapping("/preparation/projet/{projetId}")
    @Operation(summary = "Ajouter une période de préparation", description = "Crée une semaine de révisions liée à un projet.")
    @ApiResponse(responseCode = "201", description = "Période créée avec succès", content = @Content(schema = @Schema(implementation = PeriodePreparationResDto.class)))
    public ResponseEntity<PeriodePreparationResDto> ajouterPrepa(
            @PathVariable String projetId,
            @RequestBody PeriodePreparationReqDto dto) {
        return new ResponseEntity<>(periodeService.ajouterPeriodePreparation(projetId, dto), HttpStatus.CREATED);
    }

    @PutMapping("/preparation/{id}")
    @Operation(summary = "Modifier une période de préparation")
    @ApiResponse(responseCode = "200", description = "Période mise à jour", content = @Content(schema = @Schema(implementation = PeriodePreparationResDto.class)))
    public ResponseEntity<PeriodePreparationResDto> modifierPrepa(
            @PathVariable String id,
            @RequestBody PeriodePreparationReqDto dto) {
        return ResponseEntity.ok(periodeService.modifierPeriodePreparation(id, dto));
    }

    @DeleteMapping("/preparation/{id}")
    @Operation(summary = "Supprimer une période de préparation")
    public ResponseEntity<Void> supprimerPrepa(@PathVariable String id) {
        periodeService.supprimerPeriodePreparation(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/preparation/projet/{projetId}")
    @Operation(summary = "Lister les périodes de préparation d'un projet")
    public ResponseEntity<List<PeriodePreparationResDto>> getPrepas(@PathVariable String projetId) {
        return ResponseEntity.ok(periodeService.getPreparationsByProjet(projetId));
    }
}