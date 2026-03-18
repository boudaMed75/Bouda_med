package bouda.med.company.controller.User.projectmanager;

import bouda.med.company.DTO.ResolutionRenion.AjouterResolutionReqDto;
import bouda.med.company.DTO.ResolutionRenion.ResolutionResDto;
import bouda.med.company.managerServices.resolution.PMResolutionService;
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

@RestController
@RequestMapping("/api/v1/user/projectmanager/resolutions")
@PreAuthorize("isAuthenticated()")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Chef de Projet - Résolutions", description = "API de gestion des résolutions (découlant des objectifs) pour le Chef de Projet")
public class PMResolutionController {

    private final PMResolutionService pmResolutionService;

    @Operation(summary = "Créer un objectif avec résolutions", description = "Crée un objectif et ses résolutions associées en une seule requête.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Objectif et résolutions créés avec succès", content = @Content(schema = @Schema(implementation = bouda.med.company.DTO.ObjectifRenion.ObjectifResDto.class))),
            @ApiResponse(responseCode = "400", description = "Requête invalide ou accès non autorisé")
    })
    @PostMapping("/objectif-with-resolutions")
    public ResponseEntity<?> createObjectifWithResolutions(@RequestBody bouda.med.company.DTO.ObjectifRenion.AjouterObjectifAvecResolutionsDto dto) {
        try {
            return new ResponseEntity<>(pmResolutionService.createObjectifWithResolutions(dto), HttpStatus.CREATED);
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Créer une résolution", description = "Ajoute une résolution à un objectif d'une réunion gérée par le chef.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Résolution créée avec succès", content = @Content(schema = @Schema(implementation = ResolutionResDto.class))),
            @ApiResponse(responseCode = "400", description = "Requête invalide ou accès non autorisé")
    })
    @PostMapping
    public ResponseEntity<?> createResolution(@RequestBody AjouterResolutionReqDto dto) {
        try {
            return new ResponseEntity<>(pmResolutionService.createResolution(dto), HttpStatus.CREATED);
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Récupérer une résolution", description = "Retourne les détails d'une résolution si elle appartient à un projet du chef.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Résolution trouvée", content = @Content(schema = @Schema(implementation = ResolutionResDto.class))),
            @ApiResponse(responseCode = "404", description = "Résolution non trouvée")
    })
    @GetMapping("/{id}")
    public ResponseEntity<?> getResolutionById(
            @Parameter(description = "ID de la résolution") @PathVariable String id) {
        try {
            return ResponseEntity.ok(pmResolutionService.getResolutionById(id));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Lister les résolutions d'un objectif", description = "Retourne toutes les résolutions associées à un objectif spécifique d'un projet du chef.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste récupérée avec succès")
    })
    @GetMapping("/objectif/{objectifId}")
    public ResponseEntity<?> getResolutionsByObjectif(
            @Parameter(description = "ID de l'objectif") @PathVariable String objectifId) {
        try {
            return ResponseEntity.ok(pmResolutionService.getResolutionsByObjectif(objectifId));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Mettre à jour une résolution", description = "Modifie une résolution existante d'un objectif géré par le chef.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Résolution mise à jour", content = @Content(schema = @Schema(implementation = ResolutionResDto.class)))
    })
    @PutMapping("/{id}")
    public ResponseEntity<?> updateResolution(
            @Parameter(description = "ID de la résolution") @PathVariable String id,
            @RequestBody AjouterResolutionReqDto dto) {
        try {
            return ResponseEntity.ok(pmResolutionService.updateResolution(id, dto));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Supprimer une résolution", description = "Supprime une résolution d'un objectif géré par le chef.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Résolution supprimée avec succès")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteResolution(
            @Parameter(description = "ID de la résolution") @PathVariable String id) {
        try {
            pmResolutionService.deleteResolution(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return handleException(e);
        }
    }

    private ResponseEntity<?> handleException(Exception e) {
        if (e instanceof SecurityException || e instanceof IllegalArgumentException) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "BAD_REQUEST", "message", e.getMessage()));
        }
        log.error("Erreur inattendue", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "INTERNAL_ERROR", "message", "Erreur serveur inattendue : " + e.getMessage()));
    }
}
