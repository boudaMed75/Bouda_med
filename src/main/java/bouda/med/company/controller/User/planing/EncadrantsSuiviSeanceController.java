package bouda.med.company.controller.User.planing;

import bouda.med.company.encadrantsServices.planing.seancesuivi.EncadrantSuiviSeanceService;
import bouda.med.company.encadrantsServices.planing.seancesuivi.dto.CreateSuiviSeanceDto;
import bouda.med.company.encadrantsServices.planing.seancesuivi.dto.SeanceSansSuiviDto;
import bouda.med.company.encadrantsServices.planing.seancesuivi.dto.SemaineSuiviDto;
import bouda.med.company.encadrantsServices.planing.seancesuivi.dto.SuiviSeanceResponseDto;
import bouda.med.company.encadrantsServices.planing.seancesuivi.dto.UpdateSuiviSeanceDto;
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

@RestController
@RequestMapping("/api/v1/user/suivi-seances")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER')")
@Slf4j
@Tag(name = "Encadrant - Suivi des Séances", description = "Endpoints pour la gestion des suivis de séances par les encadrants")
public class EncadrantsSuiviSeanceController {

        private final EncadrantSuiviSeanceService suiviSeanceService;

        @Operation(summary = "Créer un suivi de séance", description = "Permet à un encadrant de créer le compte rendu d'une séance (présences, résumé du cours). "
                        +
                        "Soumis à des contraintes : la séance doit être dans le délai valide, " +
                        "ne pas se situer avant l'heure de début prévue et l'encadrant doit agir avant 23:59 de ce même jour.")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "201", description = "Le suivi de séance a été créé avec succès", content = @Content(mediaType = "application/json", schema = @Schema(implementation = SuiviSeanceResponseDto.class))),
                        @ApiResponse(responseCode = "400", description = "Contraintes temporelles, d'autorisation, ou de saisies non respectées", content = @Content),
                        @ApiResponse(responseCode = "404", description = "La séance n'existe pas", content = @Content)
        })
        @PostMapping
        public ResponseEntity<SuiviSeanceResponseDto> createSuiviSeance(
                        @RequestBody CreateSuiviSeanceDto createDto) {
                log.info("Requête REST: Création d'un nouveau suivi de séance");
                SuiviSeanceResponseDto responseDto = suiviSeanceService.createSuiviSeance(createDto);
                return new ResponseEntity<>(responseDto, HttpStatus.CREATED);
        }

        @Operation(summary = "Modifier le suivi d'une séance", description = "Permet à un encadrant de modifier son suivi. Les contraintes temporelles et de rattachement du professeur au module s'appliquent.")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "200", description = "Le suivi a été modifié avec succès", content = @Content(mediaType = "application/json", schema = @Schema(implementation = SuiviSeanceResponseDto.class))),
                        @ApiResponse(responseCode = "400", description = "Session hors de la période de tolérance, ou autres erreurs de logiques", content = @Content),
                        @ApiResponse(responseCode = "403", description = "Opération interdite : pas l'encadrant du module coordonné", content = @Content),
                        @ApiResponse(responseCode = "404", description = "Suivi introuvable", content = @Content)
        })
        @PatchMapping("/{suiviId}")
        public ResponseEntity<SuiviSeanceResponseDto> updateSuiviSeance(
                        @Parameter(description = "L'ID unique identifiant le suivi", required = true) @PathVariable String suiviId,
                        @RequestBody UpdateSuiviSeanceDto updateDto) {
                log.info("Requête REST: Mise à jour du suivi de séance {}", suiviId);
                SuiviSeanceResponseDto responseDto = suiviSeanceService.updateSuiviSeance(suiviId, updateDto);
                return ResponseEntity.ok(responseDto);
        }

        @Operation(summary = "Obtenir un suivi de séance spécifique", description = "Récupère les détails spécifiques d'un enregistrement cible en utilisant l'identifiant du suivi.")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "200", description = "Résultat trouvé et retourné avec succès", content = @Content(mediaType = "application/json", schema = @Schema(implementation = SuiviSeanceResponseDto.class))),
                        @ApiResponse(responseCode = "404", description = "Suivi introuvable", content = @Content)
        })
        @GetMapping("/{suiviId}")
        public ResponseEntity<SuiviSeanceResponseDto> getSuiviSeanceById(
                        @Parameter(description = "ID du suivi", required = true) @PathVariable String suiviId) {
                log.info("Requête REST: Récupération du suivi de séance {}", suiviId);
                SuiviSeanceResponseDto responseDto = suiviSeanceService.getSuiviSeanceById(suiviId);
                return ResponseEntity.ok(responseDto);
        }

        @Operation(summary = "Obtenir les suivis associés à une Séance", description = "Retourne tous les suivis (habituellement un mais formaté en liste) classés sous l'id d'une séance.")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "200", description = "Les suivis ont pu être chargés", content = @Content(mediaType = "application/json")),
                        @ApiResponse(responseCode = "403", description = "Interdit : non assigné en tant que professeur sur le module lié à ce Suivi", content = @Content)
        })
        @GetMapping("/seance/{seancePlanifieeId}")
        public ResponseEntity<List<SemaineSuiviDto>> getSuiviSeancesBySeancePlanifiee(
                        @Parameter(description = "L'ID de la séance à remonter", required = true) @PathVariable String seancePlanifieeId) {
                log.info("Requête REST: Récupération des suivis de la séance {}", seancePlanifieeId);
                List<SemaineSuiviDto> responseList = suiviSeanceService
                                .getSuiviSeancesBySeancePlanifiee(seancePlanifieeId);
                return ResponseEntity.ok(responseList);
        }

        @Operation(summary = "Identifier les séances passées non suivies", description = "Permet de vérifier les rappels/oublis de séances terminées (antérieures à l'heure locale) qui ne possèdent aucun suivi, basé sur les projets filtrés.")
        @GetMapping("/oublis")
        public ResponseEntity<List<SeanceSansSuiviDto>> getSeancesSansSuivi(
                        @Parameter(description = "ID optionnel d'un projet spécifique pour restreindre la remontée") @RequestParam(required = false) String projetId) {
                log.info("Requête REST: Récupération des suivis non-réalisés (ProjetID: {})", projetId);
                List<SeanceSansSuiviDto> forgetList = suiviSeanceService.getSeancesSansSuivi(projetId);
                return ResponseEntity.ok(forgetList);
        }

        @Operation(summary = "Supprimer un suivi de séance", description = "Supprime un enregistrement de compte rendu complet, applicable seulement si les contraintes temporelles sont respectées.")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "204", description = "Le Suivi a été supprimé sans pépin", content = @Content),
                        @ApiResponse(responseCode = "400", description = "Fermeture de la zone de temps stricte", content = @Content),
                        @ApiResponse(responseCode = "403", description = "Pas l'encadrant du mod.", content = @Content),
                        @ApiResponse(responseCode = "404", description = "Le Suivi est inconnu", content = @Content)
        })
        @DeleteMapping("/{suiviId}")
        public ResponseEntity<Void> deleteSuiviSeance(
                        @Parameter(description = "ID du compte rendu à supprimer", required = true) @PathVariable String suiviId) {
                log.info("Requête REST: Suppression du suivi {}", suiviId);
                suiviSeanceService.deleteSuiviSeance(suiviId);
                return ResponseEntity.noContent().build();
        }
}
