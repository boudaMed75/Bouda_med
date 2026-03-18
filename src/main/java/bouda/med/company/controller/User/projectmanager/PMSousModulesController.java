package bouda.med.company.controller.User.projectmanager;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import bouda.med.company.DTO.SousModules.SousModulesRequestDto;
import bouda.med.company.DTO.SousModules.SousModulesResponseDto;
import bouda.med.company.managerServices.sousModuleService.PMSousModulesService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/v1/user/projectmanager/sous-modules")
@PreAuthorize("isAuthenticated()") // Or specifically for PM role if you have one like hasRole('PROJECT_MANAGER')
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Project Manager - Sous-Modules", description = "Endpoints pour la gestion des sous-modules par un Chef de Projet")
public class PMSousModulesController {

    private final PMSousModulesService pmSousModulesService;

    @Operation(summary = "Créer un sous-module", description = "Permet à un chef de projet de créer un sous-module pour un module de ses projets.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Sous-module créé avec succès", content = @Content(schema = @Schema(implementation = SousModulesResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "Requête invalide ou module appartenant à un autre projet", content = @Content)
    })
    @PostMapping
    public ResponseEntity<?> createSousModules(
            @Parameter(description = "Détails du sous-module à créer") @RequestBody SousModulesRequestDto request) {
        try {
            return new ResponseEntity<>(
                    pmSousModulesService.createSousModules(request),
                    HttpStatus.CREATED);
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Mettre à jour un sous-module", description = "Permet à un chef de projet de modifier un de ses sous-modules.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Sous-module mis à jour", content = @Content(schema = @Schema(implementation = SousModulesResponseDto.class))),
            @ApiResponse(responseCode = "404", description = "Sous-module non trouvé", content = @Content)
    })
    @PutMapping("/{id}")
    public ResponseEntity<?> updateSousModules(
            @Parameter(description = "ID du sous-module") @PathVariable String id,
            @Parameter(description = "Nouvelles informations du sous-module") @RequestBody SousModulesRequestDto request) {
        try {
            return ResponseEntity.ok(pmSousModulesService.updateSousModules(id, request));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Supprimer un sous-module", description = "Permet à un chef de projet de supprimer un de ses sous-modules.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Sous-module supprimé avec succès"),
            @ApiResponse(responseCode = "404", description = "Sous-module non trouvé")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteSousModules(
            @Parameter(description = "ID du sous-module à supprimer") @PathVariable String id) {
        try {
            pmSousModulesService.deleteSousModules(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Obtenir un sous-module par ID", description = "Récupère les détails d'un sous-module géré par le chef de projet.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Sous-module trouvé", content = @Content(schema = @Schema(implementation = SousModulesResponseDto.class))),
            @ApiResponse(responseCode = "404", description = "Sous-module non trouvé")
    })
    @GetMapping("/{id}")
    public ResponseEntity<?> getSousModulesById(
            @Parameter(description = "ID du sous-module") @PathVariable String id) {
        try {
            return ResponseEntity.ok(pmSousModulesService.getSousModulesById(id));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Obtenir les sous-modules d'un module", description = "Récupère la liste des sous-modules appartenant à un module spécifique géré par le chef de projet.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste des sous-modules", content = @Content),
            @ApiResponse(responseCode = "400", description = "Module n'appartenant pas au chef de projet")
    })
    @GetMapping("/module/{moduleId}")
    public ResponseEntity<?> getSousModulessByModule(
            @Parameter(description = "ID du module") @PathVariable String moduleId) {
        try {
            List<SousModulesResponseDto> response = pmSousModulesService.getSousModulessByModule(moduleId);
            return ResponseEntity.ok(response);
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
