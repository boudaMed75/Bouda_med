package bouda.med.company.controller.User.projectmanager;

import bouda.med.company.DTO.ModulesDTO.ModulesDto;
import bouda.med.company.DTO.encadrantModule.ModuleWithEncadrantDto;
import bouda.med.company.managerServices.module.PMModuleService;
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

import java.util.Map;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/v1/user/projectmanager/modules")
@PreAuthorize("isAuthenticated()")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Project Manager - Modules", description = "API de gestion des modules pour le Chef de Projet")
public class PMModuleController {

    private final PMModuleService pmModuleService;

    @Operation(summary = "Créer un nouveau module", description = "Crée un module pour un projet géré par le PM et génère automatiquement ses sous-modules par défaut.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Module créé avec succès", content = @Content(schema = @Schema(implementation = ModuleWithEncadrantDto.class))),
            @ApiResponse(responseCode = "400", description = "Requête invalide ou accés non autorisé", content = @Content)
    })
    @PostMapping
    public ResponseEntity<?> createModules(@RequestBody ModulesDto dto) {
        try {
            return new ResponseEntity<>(pmModuleService.createModules(dto), HttpStatus.CREATED);
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Mettre à jour un module", description = "Modifie les informations d'un module géré par le PM.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Module mis à jour", content = @Content(schema = @Schema(implementation = ModuleWithEncadrantDto.class))),
            @ApiResponse(responseCode = "404", description = "Module non trouvé", content = @Content)
    })
    @PutMapping("/{id}")
    public ResponseEntity<?> updateModules(
            @Parameter(description = "ID du module à modifier") @PathVariable String id,
            @RequestBody ModulesDto dto) {
        try {
            return ResponseEntity.ok(pmModuleService.updateModules(id, dto));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Supprimer un module", description = "Supprime définitivement un module géré par le PM.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Module supprimé avec succès"),
            @ApiResponse(responseCode = "404", description = "Module non trouvé")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteModules(
            @Parameter(description = "ID du module à supprimer") @PathVariable String id) {
        try {
            pmModuleService.deleteModules(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Récupérer un module par ID", description = "Retourne les détails d'un module s'il appartient au PM.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Module trouvé", content = @Content(schema = @Schema(implementation = ModuleWithEncadrantDto.class))),
            @ApiResponse(responseCode = "404", description = "Module non trouvé")
    })
    @GetMapping("/{id}")
    public ResponseEntity<?> getModulesById(
            @Parameter(description = "ID du module recherché") @PathVariable String id) {
        try {
            return ResponseEntity.ok(pmModuleService.getModulesById(id));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Lister les modules par Projet", description = "Retourne la liste des modules (avec leur encadrant) associés à un projet du PM.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste des modules", content = @Content),
            @ApiResponse(responseCode = "400", description = "Projet n'appartenant pas au chef de projet")
    })
    @GetMapping("/project/{projectId}")
    public ResponseEntity<?> getModulessByProjectId(
            @Parameter(description = "ID du projet") @PathVariable String projectId) {
        try {
            return ResponseEntity.ok(pmModuleService.getModulessByProjectId(projectId));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Lister les modules par Utilisateur (Encadrant)", description = "Retourne la liste des modules supervisés par un encadrant dans les projets du PM.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste des modules", content = @Content)
    })
    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getModulessByUserId(
            @Parameter(description = "ID de l'utilisateur (encadrant)") @PathVariable String userId) {
        try {
            return ResponseEntity.ok(pmModuleService.getModulessByUserId(userId));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Liste simple (ID : Nom) par Projet", description = "Retourne une Map utile pour les listes déroulantes (Clé=ID, Valeur=Nom).")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Map des ID et Noms", content = @Content),
            @ApiResponse(responseCode = "400", description = "Projet n'appartenant pas au chef de projet")
    })
    @GetMapping("/project/{projectId}/names")
    public ResponseEntity<?> getModuleIdAndNamesByProjectId(
            @Parameter(description = "ID du projet") @PathVariable String projectId) {
        try {
            return ResponseEntity.ok(pmModuleService.getModuleIdAndNamesByProjectId(projectId));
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
