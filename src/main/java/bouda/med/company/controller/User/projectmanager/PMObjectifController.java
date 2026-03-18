package bouda.med.company.controller.User.projectmanager;

import bouda.med.company.DTO.ObjectifRenion.AjouterObjectifReqDto;
import bouda.med.company.DTO.ObjectifRenion.ObjectifResDto;
import bouda.med.company.managerServices.objectif.PMObjectifService;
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
@RequestMapping("/api/v1/user/projectmanager/objectifs")
@PreAuthorize("isAuthenticated()")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Chef de Projet - Objectifs", description = "API de gestion des objectifs de réunions pour le Chef de Projet")
public class PMObjectifController {

    private final PMObjectifService pmObjectifService;

    @Operation(summary = "Créer un objectif", description = "Ajoute un objectif à une réunion d'un projet géré par le chef.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Objectif créé avec succès", content = @Content(schema = @Schema(implementation = ObjectifResDto.class))),
            @ApiResponse(responseCode = "400", description = "Requête invalide ou accès non autorisé")
    })
    @PostMapping
    public ResponseEntity<?> createObjectif(@RequestBody AjouterObjectifReqDto dto) {
        try {
            return new ResponseEntity<>(pmObjectifService.createObjectif(dto), HttpStatus.CREATED);
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Récupérer un objectif", description = "Retourne les détails d'un objectif s'il appartient à un projet du chef.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Objectif trouvé", content = @Content(schema = @Schema(implementation = ObjectifResDto.class))),
            @ApiResponse(responseCode = "404", description = "Objectif non trouvé")
    })
    @GetMapping("/{id}")
    public ResponseEntity<?> getObjectifById(
            @Parameter(description = "ID de l'objectif") @PathVariable String id) {
        try {
            return ResponseEntity.ok(pmObjectifService.getObjectifById(id));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Lister les objectifs d'une réunion", description = "Retourne tous les objectifs associés à une réunion spécifique d'un projet du chef.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste récupérée avec succès")
    })
    @GetMapping("/renion/{renionId}")
    public ResponseEntity<?> getObjectifsByRenion(
            @Parameter(description = "ID de la réunion") @PathVariable String renionId) {
        try {
            return ResponseEntity.ok(pmObjectifService.getObjectifsByRenion(renionId));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Mettre à jour un objectif", description = "Modifie un objectif existant d'une réunion gérée par le chef.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Objectif mis à jour", content = @Content(schema = @Schema(implementation = ObjectifResDto.class)))
    })
    @PutMapping("/{id}")
    public ResponseEntity<?> updateObjectif(
            @Parameter(description = "ID de l'objectif") @PathVariable String id,
            @RequestBody AjouterObjectifReqDto dto) {
        try {
            return ResponseEntity.ok(pmObjectifService.updateObjectif(id, dto));
        } catch (Exception e) {
            return handleException(e);
        }
    }

    @Operation(summary = "Supprimer un objectif", description = "Supprime un objectif d'une réunion gérée par le chef.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Objectif supprimé avec succès")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteObjectif(
            @Parameter(description = "ID de l'objectif") @PathVariable String id) {
        try {
            pmObjectifService.deleteObjectif(id);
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
