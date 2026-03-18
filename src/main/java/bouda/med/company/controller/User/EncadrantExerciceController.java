package bouda.med.company.controller.User;

import bouda.med.company.DTO.exercice.AjouterExerciceDto;
import bouda.med.company.DTO.exercice.ExerciceResDto;
import bouda.med.company.encadrantsServices.exercice.EncadrantExerciceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/v1/user/encadrant/exercices")
@PreAuthorize("isAuthenticated()")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Encadrant - Exercices", description = "API de gestion des Exercices pour l'Encadrant")
public class EncadrantExerciceController {

    private final EncadrantExerciceService encadrantExerciceService;

    @Operation(
            summary = "Créer un exercice",
            description = "Permet à l'encadrant de créer un exercice lié à un TD ou TP de ses modules."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Exercice créé avec succès",
                    content = @Content(schema = @Schema(implementation = ExerciceResDto.class))),
            @ApiResponse(responseCode = "400", description = "Requête invalide", content = @Content),
            @ApiResponse(responseCode = "403", description = "Accès non autorisé au TD/TP", content = @Content)
    })
    @PostMapping
    public ResponseEntity<?> create(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Données de l'exercice à créer",
                    required = true,
                    content = @Content(schema = @Schema(implementation = AjouterExerciceDto.class))
            )
            @RequestBody AjouterExerciceDto dto) {
        try {
            return new ResponseEntity<>(encadrantExerciceService.create(dto), HttpStatus.CREATED);
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(
            summary = "Récupérer un exercice par ID",
            description = "Retourne les détails d'un exercice appartenant à un module de l'encadrant."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Exercice trouvé",
                    content = @Content(schema = @Schema(implementation = ExerciceResDto.class))),
            @ApiResponse(responseCode = "404", description = "Exercice non trouvé", content = @Content),
            @ApiResponse(responseCode = "403", description = "Accès non autorisé", content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(
            @Parameter(description = "ID de l'exercice") @PathVariable String id) {
        try {
            return ResponseEntity.ok(encadrantExerciceService.getById(id));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(
            summary = "Lister les exercices par TD",
            description = "Retourne la liste des exercices d'un Travaux Dirigés géré par l'encadrant."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste des exercices",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = ExerciceResDto.class)))),
            @ApiResponse(responseCode = "403", description = "TD n'appartenant pas à l'encadrant", content = @Content),
            @ApiResponse(responseCode = "404", description = "TD non trouvé", content = @Content)
    })
    @GetMapping("/travaux-diriges/{tdId}")
    public ResponseEntity<?> getByTravauxDirigesId(
            @Parameter(description = "ID du Travaux Dirigés") @PathVariable String tdId) {
        try {
            return ResponseEntity.ok(encadrantExerciceService.getByTravauxDirigesId(tdId));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(
            summary = "Lister les exercices par TP",
            description = "Retourne la liste des exercices d'un Travaux Pratiques géré par l'encadrant."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste des exercices",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = ExerciceResDto.class)))),
            @ApiResponse(responseCode = "403", description = "TP n'appartenant pas à l'encadrant", content = @Content),
            @ApiResponse(responseCode = "404", description = "TP non trouvé", content = @Content)
    })
    @GetMapping("/travaux-pratiques/{tpId}")
    public ResponseEntity<?> getByTravauxPratiquesId(
            @Parameter(description = "ID du Travaux Pratiques") @PathVariable String tpId) {
        try {
            return ResponseEntity.ok(encadrantExerciceService.getByTravauxPratiquesId(tpId));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(
            summary = "Mettre à jour un exercice",
            description = "Modifie les informations d'un exercice géré par l'encadrant."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Exercice mis à jour",
                    content = @Content(schema = @Schema(implementation = ExerciceResDto.class))),
            @ApiResponse(responseCode = "404", description = "Exercice non trouvé", content = @Content),
            @ApiResponse(responseCode = "403", description = "Accès non autorisé", content = @Content)
    })
    @PutMapping("/{id}")
    public ResponseEntity<?> update(
            @Parameter(description = "ID de l'exercice à modifier") @PathVariable String id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Données mises à jour de l'exercice",
                    required = true,
                    content = @Content(schema = @Schema(implementation = AjouterExerciceDto.class))
            )
            @RequestBody AjouterExerciceDto dto) {
        try {
            return ResponseEntity.ok(encadrantExerciceService.update(id, dto));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(
            summary = "Supprimer un exercice",
            description = "Supprime définitivement un exercice géré par l'encadrant."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Exercice supprimé avec succès"),
            @ApiResponse(responseCode = "404", description = "Exercice non trouvé", content = @Content),
            @ApiResponse(responseCode = "403", description = "Accès non autorisé", content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(
            @Parameter(description = "ID de l'exercice à supprimer") @PathVariable String id) {
        try {
            encadrantExerciceService.delete(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return handleException(e);
        }
    }

    // ========================================================================
    // GESTION DES ERREURS
    // ========================================================================

    private ResponseEntity<?> handleException(Exception e) {
        if (e instanceof NoSuchElementException) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "NOT_FOUND", "message", e.getMessage()));
        }
        if (e instanceof RuntimeException) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "BAD_REQUEST", "message", e.getMessage()));
        }
        log.error("Erreur inattendue", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "INTERNAL_ERROR", "message", "Erreur serveur inattendue"));
    }
}
