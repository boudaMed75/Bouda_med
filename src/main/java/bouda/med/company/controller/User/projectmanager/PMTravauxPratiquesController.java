package bouda.med.company.controller.User.projectmanager;

import bouda.med.company.DTO.common.ContentDetailsDto;
import bouda.med.company.DTO.common.LinkChaptersDto;
import bouda.med.company.DTO.travauxPratiques.AjouterTravauxPratiquesDto;
import bouda.med.company.DTO.travauxPratiques.TravauxPratiquesResDto;
import bouda.med.company.managerServices.travauxPratiques.PMTravauxPratiquesService;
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
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/v1/user/projectmanager/travaux-pratiques")
@PreAuthorize("isAuthenticated()")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Project Manager - Travaux Pratiques", description = "API de gestion des Travaux Pratiques pour le Chef de Projet")
public class PMTravauxPratiquesController {

    private final PMTravauxPratiquesService pmTravauxPratiquesService;

    @Operation(summary = "Créer un TP", description = "Permet au chef de projet de créer un TP dans un sous-module de ses projets.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "TP créé avec succès", content = @Content(schema = @Schema(implementation = TravauxPratiquesResDto.class))),
            @ApiResponse(responseCode = "400", description = "Requête invalide ou accès non autorisé", content = @Content)
    })
    @PostMapping
    public ResponseEntity<?> create(@RequestBody AjouterTravauxPratiquesDto dto) {
        try {
            return new ResponseEntity<>(pmTravauxPratiquesService.create(dto), HttpStatus.CREATED);
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Récupérer un TP par ID", description = "Retourne les détails d'un TP appartenant à un projet du PM.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "TP trouvé", content = @Content(schema = @Schema(implementation = TravauxPratiquesResDto.class))),
            @ApiResponse(responseCode = "404", description = "TP non trouvé")
    })
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(
            @Parameter(description = "ID du TP") @PathVariable String id) {
        try {
            return ResponseEntity.ok(pmTravauxPratiquesService.getById(id));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Lister les TPs par sous-module", description = "Retourne la liste des TPs d'un sous-module géré par le PM.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste des TPs"),
            @ApiResponse(responseCode = "400", description = "Sous-module n'appartenant pas au chef de projet")
    })
    @GetMapping("/sous-module/{sousModuleId}")
    public ResponseEntity<?> getBySousModule(
            @Parameter(description = "ID du sous-module") @PathVariable String sousModuleId) {
        try {
            return ResponseEntity.ok(pmTravauxPratiquesService.getBySousModule(sousModuleId));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Mettre à jour un TP", description = "Modifie les informations d'un TP géré par le PM.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "TP mis à jour", content = @Content(schema = @Schema(implementation = TravauxPratiquesResDto.class))),
            @ApiResponse(responseCode = "404", description = "TP non trouvé")
    })
    @PutMapping("/{id}")
    public ResponseEntity<?> update(
            @Parameter(description = "ID du TP à modifier") @PathVariable String id,
            @RequestBody AjouterTravauxPratiquesDto dto) {
        try {
            return ResponseEntity.ok(pmTravauxPratiquesService.update(id, dto));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Supprimer un TP", description = "Supprime définitivement un TP géré par le PM.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "TP supprimé avec succès"),
            @ApiResponse(responseCode = "404", description = "TP non trouvé")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(
            @Parameter(description = "ID du TP à supprimer") @PathVariable String id) {
        try {
            pmTravauxPratiquesService.delete(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Uploader un PDF pour un TP", description = "Ajoute un fichier PDF à un TP géré par le PM.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "PDF uploadé avec succès", content = @Content(schema = @Schema(implementation = TravauxPratiquesResDto.class))),
            @ApiResponse(responseCode = "404", description = "TP non trouvé")
    })
    @PostMapping("/{id}/upload")
    public ResponseEntity<?> uploadPdf(
            @Parameter(description = "ID du TP") @PathVariable String id,
            @RequestParam("file") MultipartFile file) {
        try {
            return ResponseEntity.ok(pmTravauxPratiquesService.uploadPdf(id, file));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Mettre à jour le contenu détaillé d'un TP", description = "Modifie les objectifs, pré-requis, indications et points abordés d'un TP.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Contenu mis à jour", content = @Content(schema = @Schema(implementation = TravauxPratiquesResDto.class))),
            @ApiResponse(responseCode = "404", description = "TP non trouvé")
    })
    @PatchMapping("/{id}/content")
    public ResponseEntity<?> updateContent(
            @Parameter(description = "ID du TP") @PathVariable String id,
            @RequestBody ContentDetailsDto dto) {
        try {
            return ResponseEntity.ok(pmTravauxPratiquesService.updateContent(id, dto));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Lier des chapitres à un TP", description = "Associe une liste de chapitres couverts par un TP.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Chapitres liés avec succès", content = @Content(schema = @Schema(implementation = TravauxPratiquesResDto.class))),
            @ApiResponse(responseCode = "404", description = "TP non trouvé")
    })
    @PostMapping("/{id}/link-chapters")
    public ResponseEntity<?> linkChapters(
            @Parameter(description = "ID du TP") @PathVariable String id,
            @RequestBody LinkChaptersDto dto) {
        try {
            return ResponseEntity.ok(pmTravauxPratiquesService.linkChapters(id, dto));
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
