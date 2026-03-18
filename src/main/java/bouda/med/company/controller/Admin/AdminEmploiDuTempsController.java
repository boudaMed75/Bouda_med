package bouda.med.company.controller.Admin;

import java.util.List;
import java.util.stream.Collectors;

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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import bouda.med.company.DTO.emploidutemps.CreateSeanceRequestDto;
import bouda.med.company.DTO.emploidutemps.EmploiDuTempsRequestDto;
import bouda.med.company.DTO.emploidutemps.EmploiDuTempsResponseDto;
import bouda.med.company.DTO.emploidutemps.SeanceResponseDto;
import bouda.med.company.models.EmploiDuTemps;
import bouda.med.company.models.Seance;
import bouda.med.company.models.TypeEmploiDuTemps;
import bouda.med.company.repositories.SeanceRepository;
import bouda.med.company.services.emploidutemps.EmploiDuTempsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/v1/admin/emploi-du-temps")
@RequiredArgsConstructor
@Slf4j
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Gestion des Emplois du Temps", description = "Endpoints pour la gestion des emplois du temps et séances")
@SecurityRequirement(name = "bearerAuth")
public class AdminEmploiDuTempsController {

    private final EmploiDuTempsService emploiDuTempsService;
    private final SeanceRepository seanceRepository;

    /**
     * Créer un emploi du temps pour un projet
     */
    @PostMapping
    @Operation(summary = "Créer un emploi du temps", description = "Créer un nouvel emploi du temps avec des séances de 7h00 à 23h00")
    public ResponseEntity<EmploiDuTempsResponseDto> creerEmploiDuTemps(
            @Valid @RequestBody EmploiDuTempsRequestDto request) {
        
        log.info("Création d'un emploi du temps pour le projet: {}", request.getProjetId());
        
        try {
            EmploiDuTemps emploiDuTemps = emploiDuTempsService.creerEmploiDuTemps(
                request.getProjetId(),
                request.getNom(),
                request.getDescription(),
                request.getDateDebut(),
                request.getDateFin(),
                TypeEmploiDuTemps.NORMAL
            );
            
            EmploiDuTempsResponseDto response = convertToResponseDto(emploiDuTemps);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
            
        } catch (RuntimeException e) {
            log.error("Erreur lors de la création de l'emploi du temps: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }


    /**
     * Récupérer un emploi du temps spécifique par son ID
     */
    @GetMapping("/{id}")
    @Operation(summary = "Récupérer un emploi du temps par ID", description = "Obtenir les détails complets et les statistiques d'un emploi du temps via son ID")
    public ResponseEntity<EmploiDuTempsResponseDto> getEmploiDuTempsById(@PathVariable String id) {
        try {
            // On appelle la méthode du service qui retourne déjà le DTO complet avec les stats
            EmploiDuTempsResponseDto response = emploiDuTempsService.getEmploiDuTempsById(id);
            return ResponseEntity.ok(response);
            
        } catch (RuntimeException e) {
            // Si l'ID n'est pas trouvé (le service lance une RuntimeException)
            log.error("Impossible de récupérer l'emploi du temps {}: {}", id, e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Ajouter manuellement une séance à un emploi du temps
     */
    @PostMapping("/{emploiDuTempsId}/seances")
    @Operation(summary = "Ajouter une séance", description = "Ajouter une nouvelle séance manuellement à un emploi du temps existant")
    public ResponseEntity<SeanceResponseDto> ajouterSeance(
            @PathVariable String emploiDuTempsId,
            @Valid @RequestBody CreateSeanceRequestDto request) {
        
        log.info("Ajout d'une séance pour l'emploi du temps: {}", emploiDuTempsId);
        
        try {
            SeanceResponseDto seanceCreee = emploiDuTempsService.ajouterSeance(emploiDuTempsId, request);
            return ResponseEntity.status(HttpStatus.CREATED).body(seanceCreee);
            
        } catch (RuntimeException e) {
            log.error("Erreur lors de l'ajout de la séance: {}", e.getMessage());
            // Vous pouvez retourner badRequest ou un message d'erreur plus précis selon votre gestion d'erreurs
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Récupérer l'emploi du temps d'un projet
     */

    @GetMapping("/projects-actives")
    public ResponseEntity<List<EmploiDuTempsResponseDto>> getEmploiDuTempsActuelle() {
        List<EmploiDuTempsResponseDto> emplois = emploiDuTempsService.getEmploiDuTempsActive().stream().map(
            el -> convertToResponseDto(el)
        ).collect(Collectors.toList());


        return ResponseEntity.ok(emplois);
    }
    

    @GetMapping("/projet/{projetId}")
    @Operation(summary = "Récupérer les emplois du temps d'un projet", description = "Obtenir les emplois du temps associés à un projet")
    public ResponseEntity<List<EmploiDuTempsResponseDto>> getEmploiDuTempsParProjet(@PathVariable String projetId) {
        
        List<EmploiDuTemps> edtList = emploiDuTempsService.getEmploiDuTempsParProjet(projetId);
        if (edtList.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        List<EmploiDuTempsResponseDto> response = edtList.stream()
                .map(this::convertToResponseDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    /**
     * Récupérer toutes les séances d'un emploi du temps
     */
    @GetMapping("/{emploiDuTempsId}/seances")
    @Operation(summary = "Récupérer les séances", description = "Obtenir toutes les séances d'un emploi du temps")
    public ResponseEntity<List<SeanceResponseDto>> getSeances(@PathVariable String emploiDuTempsId) {
        
        List<Seance> seances = emploiDuTempsService.getSeancesParEmploiDuTemps(emploiDuTempsId);
        List<SeanceResponseDto> response = seances.stream()
                .map(this::convertSeanceToDto)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }

    /**
     * Récupérer les séances d'un jour spécifique
     */
    @GetMapping("/{emploiDuTempsId}/seances/jour/{jour}")
    @Operation(summary = "Récupérer les séances d'un jour", description = "Obtenir les séances d'un jour spécifique")
    public ResponseEntity<List<SeanceResponseDto>> getSeancesParJour(
            @PathVariable String emploiDuTempsId,
            @PathVariable Seance.JourSemaine jour) {
        
        List<Seance> seances = emploiDuTempsService.getSeancesParJour(emploiDuTempsId, jour);
        List<SeanceResponseDto> response = seances.stream()
                .map(this::convertSeanceToDto)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }

    /**
     * Assigner un module à une séance
     */
    @PutMapping("/seance/{seanceId}/module")
    @Operation(summary = "Assigner un module à une séance", description = "Assigner un module spécifique à une séance")
    public ResponseEntity<Void> assignerModuleASeance(
            @PathVariable String seanceId,
            @RequestParam String moduleId) {
        
        try {
            emploiDuTempsService.assignerModuleASeance(seanceId, moduleId);
            log.info("Module {} assigné à la séance {}", moduleId, seanceId);
            return ResponseEntity.ok().build();
            
        } catch (RuntimeException e) {
            log.error("Erreur lors de l'assignation du module: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Mettre à jour le statut d'une séance
     */
    @PutMapping("/seance/{seanceId}/status")
    @Operation(summary = "Mettre à jour le statut d'une séance", description = "Changer le statut d'une séance")
    public ResponseEntity<Void> mettreAJourStatusSeance(
            @PathVariable String seanceId,
            @RequestParam Seance.StatusSeance status) {
        
        emploiDuTempsService.mettreAJourStatusSeance(seanceId, status);
        return ResponseEntity.ok().build();
    }

    /**
     * Récupérer les séances sans module assigné
     */
    @GetMapping("/{emploiDuTempsId}/seances/sans-module")
    @Operation(summary = "Récupérer les séances sans module", description = "Obtenir toutes les séances qui n'ont pas de module assigné")
    public ResponseEntity<List<SeanceResponseDto>> getSeancesSansModule(@PathVariable String emploiDuTempsId) {
        
        List<Seance> seances = seanceRepository.findSeancesSansModule(emploiDuTempsId);
        List<SeanceResponseDto> response = seances.stream()
                .map(this::convertSeanceToDto)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }

    /**
     * Supprimer un emploi du temps
     */
    @DeleteMapping("/{emploiDuTempsId}")
    @Operation(summary = "Supprimer un emploi du temps", description = "Supprimer un emploi du temps et toutes ses séances")
    public ResponseEntity<Void> supprimerEmploiDuTemps(@PathVariable String emploiDuTempsId) {
        
        try {
            emploiDuTempsService.supprimerEmploiDuTemps(emploiDuTempsId);
            return ResponseEntity.noContent().build();
            
        } catch (RuntimeException e) {
            log.error("Erreur lors de la suppression de l'emploi du temps: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    // ================ MÉTHODES UTILITAIRES ================

    private EmploiDuTempsResponseDto convertToResponseDto(EmploiDuTemps emploi) {
        return EmploiDuTempsResponseDto.builder()
                .id(emploi.getId())
                .nom(emploi.getNom())
                .description(emploi.getDescription())
                .dateDebut(emploi.getDateDebut())
                .dateFin(emploi.getDateFin())
                .estActif(emploi.getEstActif())
                .projetId(emploi.getProjet() != null ? emploi.getProjet().getProjectID() : null)
                .projetNom(emploi.getProjet() != null ? emploi.getProjet().getName() : null)
                // .nombreSeances(emploi.getNombreSeances())
                
                .seancesPlannifiees(seanceRepository.countByEmploiDuTempsIdAndStatus(emploi.getId(), Seance.StatusSeance.PLANIFIEE))
                .seancesTerminees(seanceRepository.countByEmploiDuTempsIdAndStatus(emploi.getId(), Seance.StatusSeance.TERMINEE))
                .seancesAnnulees(seanceRepository.countByEmploiDuTempsIdAndStatus(emploi.getId(), Seance.StatusSeance.ANNULEE))
                .seancesSansModule(seanceRepository.findSeancesSansModule(emploi.getId()).size())
                .build();
    }

    private SeanceResponseDto convertSeanceToDto(Seance seance) {
        return SeanceResponseDto.builder()
                .id(seance.getId())
                .heureDebut(seance.getHeureDebut())
                .heureFin(seance.getHeureFin())
                .jourSemaine(seance.getJourSemaine())
                .dateSeance(seance.getDateSeance())
                .statusSeance(seance.getStatusSeance())
                .salle(seance.getSalle())
                .notes(seance.getNotes())
                .dureeMinutes(seance.getDureeMinutes())
                .dureeEnHeures(seance.getDureeEnHeures())
                .moduleId(seance.getModule() != null ? seance.getModule().getId() : null)
                .moduleNom(seance.getModule() != null ? seance.getModule().getName() : null)
                .moduleDescription(seance.getModule() != null ? seance.getModule().getDescription() : null)
                .emploiDuTempsId(seance.getEmploiDuTemps() != null ? seance.getEmploiDuTemps().getId() : null)
                .emploiDuTempsNom(seance.getEmploiDuTemps() != null ? seance.getEmploiDuTemps().getNom() : null)
                .build();
    }
}