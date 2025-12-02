package bouda.med.company.services.emploidutemps;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import org.checkerframework.checker.units.qual.radians;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import bouda.med.company.dao.ProjetDao;
import bouda.med.company.models.EmploiDuTemps;
import bouda.med.company.models.Modules;
import bouda.med.company.models.Projet;
import bouda.med.company.models.Seance;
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


    public List<EmploiDuTemps> getEmploiDuTempsActive() {
        List<Projet> projets = projetRepository.findActiveProjects(new Date());

        return projets.stream().map(projet -> {
            return projet.getEmploiDuTemps();
        }).filter(Objects::nonNull).collect(Collectors.toList());

    }
    
    /**
     * Crée un emploi du temps pour un projet avec des séances de 7h00 à 23h00
     */
    public EmploiDuTemps creerEmploiDuTemps(String projetId, String nom, String description, 
                                          Date dateDebut, Date dateFin) {
        
        // Vérifier que le projet existe
        Optional<Projet> projetOpt = projetRepository.findById(projetId);
        if (projetOpt.isEmpty()) {
            throw new RuntimeException("Projet non trouvé avec l'ID: " + projetId);
        }
        
        Projet projet = projetOpt.get();
        
        // Vérifier si le projet a déjà un emploi du temps
        if (projet.getEmploiDuTemps() != null) {
            throw new RuntimeException("Le projet a déjà un emploi du temps");
        }
        
        // Créer l'emploi du temps
        EmploiDuTemps emploiDuTemps = EmploiDuTemps.builder()
                .nom(nom)
                .description(description)
                .dateDebut(dateDebut)
                .dateFin(dateFin)
                .estActif(true)
                .projet(projet)
                .build();
        
        // Sauvegarder l'emploi du temps
        EmploiDuTemps savedEmploiDuTemps = emploiDuTempsRepository.save(emploiDuTemps);
        
        // Générer les séances de 7h00 à 23h00
        genererSeancesStandard(savedEmploiDuTemps);
        
        // Mettre à jour la relation dans le projet
        projet.setEmploiDuTemps(savedEmploiDuTemps);
        projetRepository.save(projet);
        
        log.info("Emploi du temps créé pour le projet {} avec {} séances", 
                projetId, savedEmploiDuTemps.getNombreSeances());
        
        return savedEmploiDuTemps;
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
        
        // Ici vous pourriez ajouter une validation pour vérifier que le module appartient au projet
        Modules module = new Modules();
        module.setId(moduleId);
        
        seance.setModule(module);
        seanceRepository.save(seance);
        
        log.info("Module {} assigné à la séance {}", moduleId, seanceId);
    }
    
    /**
     * Récupère l'emploi du temps d'un projet
     */
    public Optional<EmploiDuTemps> getEmploiDuTempsParProjet(String projetId) {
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
                emploi.getProjet().setEmploiDuTemps(null);
                projetRepository.save(emploi.getProjet());
            }
            
            // Supprimer l'emploi du temps
            emploiDuTempsRepository.delete(emploi);
            
            log.info("Emploi du temps {} supprimé avec toutes ses séances", emploiDuTempsId);
        }
    }
}