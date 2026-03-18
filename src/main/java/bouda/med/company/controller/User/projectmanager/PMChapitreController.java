package bouda.med.company.controller.User.projectmanager;

import bouda.med.company.DTO.chapitre.AjouterChapitreAvecTachesDto;
import bouda.med.company.DTO.chapitre.AjouterChapitreDto;
import bouda.med.company.DTO.chapitre.ChapitreResDto;
import bouda.med.company.managerServices.chapitre.PMChapitreService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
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

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/v1/user/projectmanager/chapitres")
@PreAuthorize("isAuthenticated()")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Project Manager - Chapitres", description = "API de gestion des chapitres pour le Chef de Projet")
public class PMChapitreController {

    private final PMChapitreService pmChapitreService;

    @Operation(summary = "Créer un chapitre", description = "Permet au chef de projet de créer un chapitre dans un sous-module de ses projets.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Chapitre créé avec succès", content = @Content(schema = @Schema(implementation = ChapitreResDto.class))),
            @ApiResponse(responseCode = "400", description = "Requête invalide ou accès non autorisé", content = @Content)
    })
    @PostMapping
    public ResponseEntity<?> create(@RequestBody AjouterChapitreDto dto) {
        try {
            return new ResponseEntity<>(pmChapitreService.create(dto), HttpStatus.CREATED);
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Créer un chapitre principal", description = "Crée un chapitre avec le type PRINCIPAL dans un sous-module du PM.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Chapitre principal créé avec succès", content = @Content(schema = @Schema(implementation = ChapitreResDto.class))),
            @ApiResponse(responseCode = "400", description = "Requête invalide", content = @Content)
    })
    @PostMapping("/principal")
    public ResponseEntity<?> createPrincipal(@RequestBody AjouterChapitreDto dto) {
        try {
            return new ResponseEntity<>(pmChapitreService.createPrincipal(dto), HttpStatus.CREATED);
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Créer des chapitres avec tâches", description = "Crée plusieurs chapitres avec leurs tâches associées en une seule requête.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Résultat de la création (true = tout OK, false = erreurs partielles)"),
            @ApiResponse(responseCode = "400", description = "Requête invalide", content = @Content)
    })
    @PostMapping("/avec-taches")
    public ResponseEntity<?> createChapitreAvecTaches(@RequestBody List<AjouterChapitreAvecTachesDto> dtos) {
        try {
            boolean result = pmChapitreService.createChapitreAvecTaches(dtos);
            return ResponseEntity.ok(Map.of("success", result));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Créer plusieurs chapitres", description = "Crée plusieurs chapitres et retourne les succès et les échecs.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Map avec les listes 'success' et 'failure'"),
            @ApiResponse(responseCode = "400", description = "Requête invalide", content = @Content)
    })
    @PostMapping("/bulk")
    public ResponseEntity<?> craetePlusieurChapitre(@RequestBody List<AjouterChapitreDto> chapitreDtos) {
        try {
            return ResponseEntity.ok(pmChapitreService.craetePlusieurChapitre(chapitreDtos));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Récupérer un chapitre par ID", description = "Retourne les détails d'un chapitre appartenant à un projet du PM.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Chapitre trouvé", content = @Content(schema = @Schema(implementation = ChapitreResDto.class))),
            @ApiResponse(responseCode = "404", description = "Chapitre non trouvé")
    })
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(
            @Parameter(description = "ID du chapitre") @PathVariable String id) {
        try {
            return ResponseEntity.ok(pmChapitreService.getById(id));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Lister les chapitres par sous-module", description = "Retourne la liste des chapitres d'un sous-module géré par le PM.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste des chapitres", content = @Content),
            @ApiResponse(responseCode = "400", description = "Sous-module n'appartenant pas au chef de projet")
    })
    @GetMapping("/sous-module/{sousModuleId}")
    public ResponseEntity<?> getBySousModule(
            @Parameter(description = "ID du sous-module") @PathVariable String sousModuleId) {
        try {
            return ResponseEntity.ok(pmChapitreService.getBySousModule(sousModuleId));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Mettre à jour un chapitre", description = "Modifie les informations d'un chapitre géré par le PM.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Chapitre mis à jour", content = @Content(schema = @Schema(implementation = ChapitreResDto.class))),
            @ApiResponse(responseCode = "404", description = "Chapitre non trouvé")
    })
    @PutMapping("/{id}")
    public ResponseEntity<?> update(
            @Parameter(description = "ID du chapitre à modifier") @PathVariable String id,
            @RequestBody AjouterChapitreDto dto) {
        try {
            return ResponseEntity.ok(pmChapitreService.update(id, dto));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Supprimer un chapitre", description = "Supprime définitivement un chapitre géré par le PM.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Chapitre supprimé avec succès"),
            @ApiResponse(responseCode = "404", description = "Chapitre non trouvé")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(
            @Parameter(description = "ID du chapitre à supprimer") @PathVariable String id) {
        try {
            pmChapitreService.delete(id);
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
