package bouda.med.company.controller.User.health;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import bouda.med.company.encadrantsServices.health.sousmodule.EncadrantSousModuleHealthService;
import bouda.med.company.encadrantsServices.health.sousmodule.dto.SousModuleHealthDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/user/health")
@RequiredArgsConstructor
@Tag(name = "Sous-Module Health", description = "Endpoints pour l'évaluation de la santé des sous-modules d'un projet")
public class EncadrantsHealthController {

    private final EncadrantSousModuleHealthService encadrantSousModuleHealthService;

    @Operation(
            summary = "Obtenir l'état de santé des sous-modules",
            description = "Récupère l'état de santé de tous les sous-modules d'un projet spécifique " +
                    "où l'utilisateur actuellement connecté agit en tant qu'encadrant. " +
                    "Un sous-module est considéré en bonne santé s'il possède au moins un chapitre par période de 14 jours.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "État de santé récupéré avec succès",
                            content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = SousModuleHealthDto.class))),
                    @ApiResponse(responseCode = "401", description = "Non autorisé - Utilisateur non authentifié", content = @Content),
                    @ApiResponse(responseCode = "403", description = "Accès refusé - L'utilisateur n'a pas les droits nécessaires", content = @Content),
                    @ApiResponse(responseCode = "404", description = "Projet non trouvé", content = @Content)
            }
    )
    @PreAuthorize("hasRole('USER')")
    @GetMapping("/sous-modules/project/{projectId}")
    public ResponseEntity<List<SousModuleHealthDto>> getSousModuleHealthByProject(
            @Parameter(description = "ID unique du projet", required = true)
            @PathVariable String projectId) {

        List<SousModuleHealthDto> healthReport = encadrantSousModuleHealthService.getSousModuleHealthByProject(projectId);
        
        return ResponseEntity.ok(healthReport);
    }
}
