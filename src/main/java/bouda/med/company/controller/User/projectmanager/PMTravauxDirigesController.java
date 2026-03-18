package bouda.med.company.controller.User.projectmanager;

import bouda.med.company.DTO.common.ContentDetailsDto;
import bouda.med.company.DTO.common.LinkChaptersDto;
import bouda.med.company.DTO.travauxDiriges.AjouterTravauxDirigesDto;
import bouda.med.company.DTO.travauxDiriges.TravauxDirigesResDto;
import bouda.med.company.managerServices.travauxDiriges.PMTravauxDirigesService;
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
@RequestMapping("/api/v1/user/projectmanager/travaux-diriges")
@PreAuthorize("isAuthenticated()")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Project Manager - Travaux Dirigés", description = "API de gestion des Travaux Dirigés pour le Chef de Projet")
public class PMTravauxDirigesController {

    private final PMTravauxDirigesService pmTravauxDirigesService;

    @Operation(summary = "Créer un TD", description = "Permet au chef de projet de créer un TD dans un sous-module de ses projets.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "TD créé avec succès", content = @Content(schema = @Schema(implementation = TravauxDirigesResDto.class))),
            @ApiResponse(responseCode = "400", description = "Requête invalide ou accès non autorisé", content = @Content)
    })
    @PostMapping
    public ResponseEntity<?> create(@RequestBody AjouterTravauxDirigesDto dto) {
        try {
            return new ResponseEntity<>(pmTravauxDirigesService.create(dto), HttpStatus.CREATED);
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Récupérer un TD par ID", description = "Retourne les détails d'un TD appartenant à un projet du PM.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "TD trouvé", content = @Content(schema = @Schema(implementation = TravauxDirigesResDto.class))),
            @ApiResponse(responseCode = "404", description = "TD non trouvé")
    })
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(
            @Parameter(description = "ID du TD") @PathVariable String id) {
        try {
            return ResponseEntity.ok(pmTravauxDirigesService.getById(id));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Lister les TDs par sous-module", description = "Retourne la liste des TDs d'un sous-module géré par le PM.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste des TDs"),
            @ApiResponse(responseCode = "400", description = "Sous-module n'appartenant pas au chef de projet")
    })
    @GetMapping("/sous-module/{sousModuleId}")
    public ResponseEntity<?> getBySousModule(
            @Parameter(description = "ID du sous-module") @PathVariable String sousModuleId) {
        try {
            return ResponseEntity.ok(pmTravauxDirigesService.getBySousModule(sousModuleId));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Mettre à jour un TD", description = "Modifie les informations d'un TD géré par le PM.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "TD mis à jour", content = @Content(schema = @Schema(implementation = TravauxDirigesResDto.class))),
            @ApiResponse(responseCode = "404", description = "TD non trouvé")
    })
    @PutMapping("/{id}")
    public ResponseEntity<?> update(
            @Parameter(description = "ID du TD à modifier") @PathVariable String id,
            @RequestBody AjouterTravauxDirigesDto dto) {
        try {
            return ResponseEntity.ok(pmTravauxDirigesService.update(id, dto));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Supprimer un TD", description = "Supprime définitivement un TD géré par le PM.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "TD supprimé avec succès"),
            @ApiResponse(responseCode = "404", description = "TD non trouvé")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(
            @Parameter(description = "ID du TD à supprimer") @PathVariable String id) {
        try {
            pmTravauxDirigesService.delete(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Uploader un PDF pour un TD", description = "Ajoute un fichier PDF à un TD géré par le PM.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "PDF uploadé avec succès", content = @Content(schema = @Schema(implementation = TravauxDirigesResDto.class))),
            @ApiResponse(responseCode = "404", description = "TD non trouvé")
    })
    @PostMapping("/{id}/upload")
    public ResponseEntity<?> uploadPdf(
            @Parameter(description = "ID du TD") @PathVariable String id,
            @RequestParam("file") MultipartFile file) {
        try {
            return ResponseEntity.ok(pmTravauxDirigesService.uploadPdf(id, file));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Mettre à jour le contenu détaillé d'un TD", description = "Modifie les objectifs, pré-requis, indications et points abordés d'un TD.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Contenu mis à jour", content = @Content(schema = @Schema(implementation = TravauxDirigesResDto.class))),
            @ApiResponse(responseCode = "404", description = "TD non trouvé")
    })
    @PatchMapping("/{id}/content")
    public ResponseEntity<?> updateContent(
            @Parameter(description = "ID du TD") @PathVariable String id,
            @RequestBody ContentDetailsDto dto) {
        try {
            return ResponseEntity.ok(pmTravauxDirigesService.updateContent(id, dto));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Lier des chapitres à un TD", description = "Associe une liste de chapitres couverts par un TD.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Chapitres liés avec succès", content = @Content(schema = @Schema(implementation = TravauxDirigesResDto.class))),
            @ApiResponse(responseCode = "404", description = "TD non trouvé")
    })
    @PostMapping("/{id}/link-chapters")
    public ResponseEntity<?> linkChapters(
            @Parameter(description = "ID du TD") @PathVariable String id,
            @RequestBody LinkChaptersDto dto) {
        try {
            return ResponseEntity.ok(pmTravauxDirigesService.linkChapters(id, dto));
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
