package bouda.med.company.services.emploidutemps;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import bouda.med.company.dao.ProjetDao;
import bouda.med.company.DTO.emploidutemps.CreateSeanceRequestDto;
import bouda.med.company.DTO.emploidutemps.EmploiDuTempsResponseDto;
import bouda.med.company.DTO.emploidutemps.SeanceResponseDto; // Assurez-vous d'avoir ce DTO ou ajustez l'import
import bouda.med.company.models.EmploiDuTemps;
import bouda.med.company.models.Modules;
import bouda.med.company.models.Projet;
import bouda.med.company.models.Seance;
import bouda.med.company.models.TypeEmploiDuTemps;
import bouda.med.company.repositories.EmploiDuTempsRepository;
import bouda.med.company.repositories.SeanceRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class EmploiDuTempsService {
    
    private final EmploiDuTempsRepository emploiDuTempsRepository;
    private final SeanceRepository seanceRepository;
    private final ProjetDao projetRepository;

    /**
     * Récupère la liste des emplois du temps actifs via les projets actifs
     */
    public List<EmploiDuTemps> getEmploiDuTempsActive() {
        // 1. Récupérer les projets actifs
        List<Projet> projets = projetRepository.findActiveProjects(new Date());

        return projets.stream()
                // 2. Récupérer la LISTE des emplois du temps pour chaque projet
                .map(Projet::getEmploisDuTemps) 
                
                // 3. Filtrer les listes nulles (sécurité)
                .filter(Objects::nonNull)
                
                // 4. "Aplatir" le flux : Convertit Stream<List<Emploi>> en Stream<Emploi>
                .flatMap(List::stream)
                
                // 5. (Optionnel) Filtrer pour ne garder que les emplois du temps marqués "actifs"
                // .filter(edt -> Boolean.TRUE.equals(edt.getEstActif()))
                
                .collect(Collectors.toList());
    }
    
    /**
     * Crée un emploi du temps pour un projet avec des séances de 7h00 à 23h00
     */
    public EmploiDuTemps creerEmploiDuTemps(String projetId, String nom, String description, 
                                            Date dateDebut, Date dateFin, TypeEmploiDuTemps type) {
        
        // Vérifier que le projet existe
        Optional<Projet> projetOpt = projetRepository.findById(projetId);
        if (projetOpt.isEmpty()) {
            throw new RuntimeException("Projet non trouvé avec l'ID: " + projetId);
        }
        
        Projet projet = projetOpt.get();
        
        // Créer l'emploi du temps
        EmploiDuTemps emploiDuTemps = EmploiDuTemps.builder()
                .nom(nom)
                .description(description)
                .dateDebut(dateDebut)
                .dateFin(dateFin)
                .estActif(true)
                .type(type)
                .projet(projet)
                .build();
        
        // Sauvegarder l'emploi du temps
        EmploiDuTemps savedEmploiDuTemps = emploiDuTempsRepository.save(emploiDuTemps);
        
        // Générer les séances de 7h00 à 23h00
        //genererSeancesStandard(savedEmploiDuTemps);
        
        // Mettre à jour la relation dans le projet
        projetRepository.save(projet);
        
        return savedEmploiDuTemps;
    }


    // N'oubliez pas d'ajouter l'import en haut :
    // import bouda.med.company.DTO.emploidutemps.CreateSeanceRequestDto;

    /**
     * Ajoute une nouvelle séance manuellement à un emploi du temps existant
     */
    public SeanceResponseDto ajouterSeance(String emploiDuTempsId, CreateSeanceRequestDto request) {
        
        // 1. Vérifier que l'emploi du temps existe
        EmploiDuTemps edt = emploiDuTempsRepository.findById(emploiDuTempsId)
                .orElseThrow(() -> new RuntimeException("Emploi du temps non trouvé avec l'ID: " + emploiDuTempsId));

        // 2. Validation basique des heures
        if (request.getHeureDebut().isAfter(request.getHeureFin())) {
            throw new RuntimeException("L'heure de début ne peut pas être après l'heure de fin");
        }

        // 3. Construction de la séance
        Seance seance = Seance.builder()
                .heureDebut(request.getHeureDebut())
                .heureFin(request.getHeureFin())
                .jourSemaine(request.getJourSemaine())
                .dateSeance(request.getDateSeance())
                // Si le status est null, on met PLANIFIEE par défaut
                .statusSeance(request.getStatus() != null ? request.getStatus() : Seance.StatusSeance.PLANIFIEE)
                .salle(request.getSalle())
                .notes(request.getNotes())
                .emploiDuTemps(edt)
                .build();

        // 4. Calcul manuel de la durée (bien que @PrePersist le fasse, c'est mieux de l'avoir pour le retour DTO immédiat)
        seance.setDureeMinutes((int) java.time.Duration.between(request.getHeureDebut(), request.getHeureFin()).toMinutes());

        // 5. Gestion du Module (si un ID est fourni)
        if (request.getModuleId() != null && !request.getModuleId().isEmpty()) {
            Modules module = new Modules();
            module.setId(request.getModuleId());
            // Idéalement, vérifiez si le module existe via un ModuleRepository si nécessaire
            seance.setModule(module);
        }

        // 6. Sauvegarde
        Seance savedSeance = seanceRepository.save(seance);
        
        log.info("Nouvelle séance ajoutée à l'emploi du temps {}: {} - {}", 
                emploiDuTempsId, savedSeance.getJourSemaine(), savedSeance.getHeureDebut());

        // 7. Retourner le DTO
        return mapToSeanceDto(savedSeance);
    }
    
    /**
     * Génère des séances standard de 7h00 à 23h00 (créneaux d'1 heure)
     */
    public void genererSeancesStandard(EmploiDuTemps emploiDuTemps) {
        List<Seance> seances = new ArrayList<>();
        
        // Générer des créneaux d'1 heure de 7h00 à 23h00
        for (int heure = 7; heure < 23; heure++) {
            LocalTime heureDebut = LocalTime.of(heure, 0);
            LocalTime heureFin = LocalTime.of(heure + 1, 0);
            
            // Créer une séance pour chaque jour de la semaine
            for (Seance.JourSemaine jour : Seance.JourSemaine.values()) {
                Seance seance = Seance.builder()
                        .heureDebut(heureDebut)
                        .heureFin(heureFin)
                        .jourSemaine(jour)
                        .statusSeance(Seance.StatusSeance.PLANIFIEE)
                        .emploiDuTemps(emploiDuTemps)
                        .dureeMinutes(60) // 1 heure
                        .build();
                
                seances.add(seance);
            }
        }
        
        // Sauvegarder toutes les séances
        seanceRepository.saveAll(seances);
        
        log.info("Générées {} séances pour l'emploi du temps {}", 
                seances.size(), emploiDuTemps.getId());
    }
    
    /**
     * Assigne un module à une séance spécifique
     */
    public void assignerModuleASeance(String seanceId, String moduleId) {
        Optional<Seance> seanceOpt = seanceRepository.findById(seanceId);
        if (seanceOpt.isEmpty()) {
            throw new RuntimeException("Séance non trouvée avec l'ID: " + seanceId);
        }
        
        Seance seance = seanceOpt.get();
        
        Modules module = new Modules();
        module.setId(moduleId);
        
        seance.setModule(module);
        seanceRepository.save(seance);
        
        log.info("Module {} assigné à la séance {}", moduleId, seanceId);
    }
    
    /**
     * Récupère les emplois du temps d'un projet
     */
    public List<EmploiDuTemps> getEmploiDuTempsParProjet(String projetId) {
        return emploiDuTempsRepository.findByProjetProjectID(projetId);
    }
    
    /**
     * Récupère toutes les séances d'un emploi du temps
     */
    public List<Seance> getSeancesParEmploiDuTemps(String emploiDuTempsId) {
        return seanceRepository.findByEmploiDuTempsIdOrderByJourSemaineAscHeureDebutAsc(emploiDuTempsId);
    }
    
    /**
     * Récupère les séances d'un jour spécifique
     */
    public List<Seance> getSeancesParJour(String emploiDuTempsId, Seance.JourSemaine jour) {
        return seanceRepository.findByEmploiDuTempsIdAndJourSemaineOrderByHeureDebutAsc(emploiDuTempsId, jour);
    }
    
    /**
     * Met à jour le statut d'une séance
     */
    public void mettreAJourStatusSeance(String seanceId, Seance.StatusSeance nouveauStatus) {
        Optional<Seance> seanceOpt = seanceRepository.findById(seanceId);
        if (seanceOpt.isPresent()) {
            Seance seance = seanceOpt.get();
            seance.setStatusSeance(nouveauStatus);
            seanceRepository.save(seance);
            
            log.info("Status de la séance {} mis à jour: {}", seanceId, nouveauStatus);
        }
    }
    
    /**
     * Supprime un emploi du temps et toutes ses séances
     */
    public void supprimerEmploiDuTemps(String emploiDuTempsId) {
        Optional<EmploiDuTemps> emploiOpt = emploiDuTempsRepository.findById(emploiDuTempsId);
        if (emploiOpt.isPresent()) {
            EmploiDuTemps emploi = emploiOpt.get();
            
            // Supprimer d'abord toutes les séances
            seanceRepository.deleteByEmploiDuTempsId(emploiDuTempsId);
            
            // Mettre à jour la relation dans le projet
            if (emploi.getProjet() != null) {
                projetRepository.save(emploi.getProjet());
            }
            
            // Supprimer l'emploi du temps
            emploiDuTempsRepository.delete(emploi);
            
            log.info("Emploi du temps {} supprimé avec toutes ses séances", emploiDuTempsId);
        }
    }

    // =========================================================================
    // NOUVELLE METHODE AJOUTÉE : getEmploiDuTempsById avec DTO
    // =========================================================================

    /**
     * Récupère un emploi du temps par son ID et retourne le DTO complet avec statistiques
     */
    public EmploiDuTempsResponseDto getEmploiDuTempsById(String id) {
        // 1. Récupérer l'entité EmploiDuTemps
        EmploiDuTemps edt = emploiDuTempsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Emploi du temps non trouvé avec l'ID: " + id));

        // 2. Récupérer la liste des séances ordonnées
        List<Seance> seances = seanceRepository.findByEmploiDuTempsIdOrderByJourSemaineAscHeureDebutAsc(id);

        // 3. Calculer les statistiques
        long planifiees = seances.stream()
                .filter(s -> s.getStatusSeance() == Seance.StatusSeance.PLANIFIEE).count();
        
        long terminees = seances.stream()
                // Assurez-vous que l'enum TERMINEE existe dans votre StatusSeance, sinon retirez cette ligne
                .filter(s -> "TERMINEE".equals(s.getStatusSeance().name())).count(); 
        
        long annulees = seances.stream()
                 // Assurez-vous que l'enum ANNULEE existe, sinon retirez cette ligne
                .filter(s -> "ANNULEE".equals(s.getStatusSeance().name())).count();
        
        long sansModule = seances.stream()
                .filter(s -> s.getModule() == null).count();

        // 4. Mapper les séances vers SeanceResponseDto
        List<SeanceResponseDto> seancesDto = seances.stream()
                .map(this::mapToSeanceDto)
                .collect(Collectors.toList());

        // 5. Construire et retourner le DTO final
        return EmploiDuTempsResponseDto.builder()
                .id(edt.getId())
                .nom(edt.getNom())
                .description(edt.getDescription())
                .dateDebut(edt.getDateDebut())
                .dateFin(edt.getDateFin())
                .estActif(edt.getEstActif())
                .type(edt.getType())
                
                // Info Projet
                .projetId(edt.getProjet() != null ? edt.getProjet().getProjectID() : null)
                .projetNom(edt.getProjet() != null ? edt.getProjet().getName() : "Aucun projet")
                
                // Stats et Listes
                .nombreSeances(seances.size())
                .seances(seancesDto)
                .seancesPlannifiees(planifiees)
                .seancesTerminees(terminees)
                .seancesAnnulees(annulees)
                .seancesSansModule(sansModule)
                .build();
    }

    /**
     * Méthode utilitaire pour convertir une entité Seance en DTO.
     */
    private SeanceResponseDto mapToSeanceDto(Seance seance) {
        return SeanceResponseDto.builder()
                .id(seance.getId())
                .heureDebut(seance.getHeureDebut())
                .heureFin(seance.getHeureFin())
                .jourSemaine(seance.getJourSemaine())
                .statusSeance(seance.getStatusSeance()) // Assurez-vous que le type correspond (Enum vs String)
                // Info Module
                .moduleId(seance.getModule() != null ? seance.getModule().getId() : null)
                .moduleNom(seance.getModule() != null ? seance.getModule().getName() : null) 
                .build();
    }
}