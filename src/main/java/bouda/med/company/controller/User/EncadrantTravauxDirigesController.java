package bouda.med.company.controller.User;

import bouda.med.company.DTO.common.ContentDetailsDto;
import bouda.med.company.DTO.common.LinkChaptersDto;
import bouda.med.company.DTO.travauxDiriges.AjouterTravauxDirigesDto;
import bouda.med.company.DTO.travauxDiriges.TravauxDirigesResDto;
import bouda.med.company.encadrantsServices.travauxDirigesService.EncadrantTravauxDirigesService;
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
@RequestMapping("/api/v1/user/encadrant/td")
@PreAuthorize("isAuthenticated()")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Encadrant - Travaux Dirigés", description = "API de gestion des Travaux Dirigés pour l'Encadrant")
public class EncadrantTravauxDirigesController {

    private final EncadrantTravauxDirigesService encadrantTravauxDirigesService;
    private final bouda.med.company.encadrantsServices.travauxDirigesService.EncadrantTDSubmissionService encadrantTDSubmissionService;

    @Operation(summary = "Créer un TD", description = "Permet à l'encadrant de créer un TD dans ses sous-modules.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "TD créé avec succès", content = @Content(schema = @Schema(implementation = TravauxDirigesResDto.class))),
            @ApiResponse(responseCode = "400", description = "Requête invalide ou accès non autorisé", content = @Content)
    })
    @PostMapping
    public ResponseEntity<?> create(@RequestBody AjouterTravauxDirigesDto dto) {
        try {
            return new ResponseEntity<>(encadrantTravauxDirigesService.create(dto), HttpStatus.CREATED);
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Récupérer un TD par ID", description = "Retourne les détails d'un TD géré par l'encadrant.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "TD trouvé", content = @Content(schema = @Schema(implementation = TravauxDirigesResDto.class))),
            @ApiResponse(responseCode = "404", description = "TD non trouvé")
    })
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(
            @Parameter(description = "ID du TD") @PathVariable String id) {
        try {
            return ResponseEntity.ok(encadrantTravauxDirigesService.getById(id));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Lister les TDs par sous-module", description = "Retourne la liste des TDs d'un sous-module géré par l'encadrant.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste des TDs"),
            @ApiResponse(responseCode = "400", description = "Sous-module n'appartenant pas à l'encadrant")
    })
    @GetMapping("/sous-module/{sousModuleId}")
    public ResponseEntity<?> getBySousModule(
            @Parameter(description = "ID du sous-module") @PathVariable String sousModuleId) {
        try {
            return ResponseEntity.ok(encadrantTravauxDirigesService.getBySousModule(sousModuleId));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Mettre à jour un TD", description = "Modifie les informations d'un TD géré par l'encadrant.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "TD mis à jour", content = @Content(schema = @Schema(implementation = TravauxDirigesResDto.class))),
            @ApiResponse(responseCode = "404", description = "TD non trouvé")
    })
    @PutMapping("/{id}")
    public ResponseEntity<?> update(
            @Parameter(description = "ID du TD à modifier") @PathVariable String id,
            @RequestBody AjouterTravauxDirigesDto dto) {
        try {
            return ResponseEntity.ok(encadrantTravauxDirigesService.update(id, dto));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Supprimer un TD", description = "Supprime définitivement un TD géré par l'encadrant.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "TD supprimé avec succès"),
            @ApiResponse(responseCode = "404", description = "TD non trouvé")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(
            @Parameter(description = "ID du TD à supprimer") @PathVariable String id) {
        try {
            encadrantTravauxDirigesService.delete(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Uploader un PDF pour un TD", description = "Ajoute un fichier PDF à un TD géré par l'encadrant.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "PDF uploadé avec succès", content = @Content(schema = @Schema(implementation = TravauxDirigesResDto.class))),
            @ApiResponse(responseCode = "404", description = "TD non trouvé")
    })
    @PostMapping("/{id}/upload")
    public ResponseEntity<?> uploadPdf(
            @Parameter(description = "ID du TD") @PathVariable String id,
            @RequestParam("file") MultipartFile file) {
        try {
            return ResponseEntity.ok(encadrantTravauxDirigesService.uploadPdf(id, file));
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
            return ResponseEntity.ok(encadrantTravauxDirigesService.updateContent(id, dto));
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
            return ResponseEntity.ok(encadrantTravauxDirigesService.linkChapters(id, dto));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Récupérer les soumissions d'un TD", description = "Retourne la liste des soumissions d'un TD géré par l'encadrant.")
    @GetMapping("/{tdId}/submissions")
    public ResponseEntity<?> getSubmissionsByTd(
            @Parameter(description = "ID du TD") @PathVariable String tdId) {
        try {
            return ResponseEntity.ok(encadrantTDSubmissionService.getSubmissionsByTD(tdId));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Noter une soumission de TD", description = "Permet à l'encadrant de noter une soumission spécifique.")
    @PostMapping("/submissions/{submissionId}/grade")
    public ResponseEntity<?> gradeSubmission(
            @Parameter(description = "ID de la soumission") @PathVariable String submissionId,
            @RequestBody bouda.med.company.DTO.submission.GradeSubmissionDto gradeDto) {
        try {
            return ResponseEntity.ok(encadrantTDSubmissionService.gradeSubmission(submissionId, gradeDto));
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
