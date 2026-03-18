package bouda.med.company.controller.User;

import bouda.med.company.DTO.encadrants.DashbordResponseDto;
import bouda.med.company.DTO.encadrants.arbre.ArbrePresenceDto;
import bouda.med.company.encadrantsServices.encadrantsServices.EncadrantsInformationsServices;
import bouda.med.company.security.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/v1/user/encadrants-info")
@PreAuthorize("hasRole('USER')")
@RequiredArgsConstructor
@Tag(name = "Encadrants - Informations", description = "API d'informations pour l'encadrant connecté")
public class EncadrantsInformationController {

    private final EncadrantsInformationsServices encadrantsInformationsServices;
    private final SecurityUtils securityUtils;

    // =========================================================================
    // DASHBOARD
    // =========================================================================

    @Operation(
        summary = "Tableau de bord",
        description = "Retourne les informations du tableau de bord de l'encadrant connecté : projet, modules et réunions."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Données du dashboard",
                     content = @Content(schema = @Schema(implementation = DashbordResponseDto.class))),
        @ApiResponse(responseCode = "400", description = "Erreur", content = @Content)
    })
    @GetMapping("/dashboard")
    public ResponseEntity<DashbordResponseDto> getDashboardInformations() {
        System.out.println(securityUtils.getCurrentUserIdOrThrow());
        return ResponseEntity.ok(encadrantsInformationsServices.getDashbordInformations());
    }

    // =========================================================================
    // ARBRE DE PRÉSENCE
    // =========================================================================

    @Operation(
        summary = "Arbre de présence",
        description = "Retourne l'arbre complet des entités pédagogiques "
                    + "(modules → sous-modules → chapitres / TD / TP) "
                    + "du projet actuel encadré par l'utilisateur connecté. "
                    + "Chaque nœud expose uniquement son id et son libellé."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Arbre de présence retourné avec succès",
                     content = @Content(schema = @Schema(implementation = ArbrePresenceDto.class))),
        @ApiResponse(responseCode = "404", description = "Aucun projet actif trouvé", content = @Content),
        @ApiResponse(responseCode = "400", description = "Erreur inattendue", content = @Content)
    })
    @GetMapping("/arbre-presence")
    public ResponseEntity<?> getArbrePresence() {
        try {
            return ResponseEntity.ok(encadrantsInformationsServices.getArbrePresence());
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "NOT_FOUND", "message", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "BAD_REQUEST", "message", e.getMessage()));
        }
    }
}