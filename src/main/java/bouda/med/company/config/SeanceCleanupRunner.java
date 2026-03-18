package bouda.med.company.config;

import bouda.med.company.models.EmploiDuTemps;
import bouda.med.company.repositories.EmploiDuTempsRepository;
import bouda.med.company.repositories.SeanceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
@Order(2) // S'exécute après l'initialisation de la BDD si vous avez d'autres runners
public class SeanceCleanupRunner implements CommandLineRunner {

    private final EmploiDuTempsRepository emploiDuTempsRepository;
    private final SeanceRepository seanceRepository;

    @Override
    @Transactional // Nécessaire pour gérer la session Hibernate et le Lazy Loading
    public void run(String... args) throws Exception {
        
        // --- CHOISISSEZ L'UNE DES DEUX MÉTHODES CI-DESSOUS ---
        
        // OPTION 1 : Suppression propre via le Parent (Recommandé avec orphanRemoval=true)
        //supprimerViaParent();

        System.out.println("SeanceCleanupRunner executed!");

        // OPTION 2 : Suppression massive directe (Plus rapide si beaucoup de données)
        // supprimerDirectement();
    }

    /**
     * Méthode recommandée : 
     * Vide la liste des séances dans l'objet EmploiDuTemps.
     * Hibernate détecte que les enfants sont orphelins et lance les DELETE.
     */
    public void supprimerViaParent() {
        log.info("Début du nettoyage des séances via EmploiDuTemps...");
        
        List<EmploiDuTemps> tousLesEmplois = emploiDuTempsRepository.findAll();
        
        if (tousLesEmplois.isEmpty()) {
            log.info("Aucun emploi du temps trouvé.");
            return;
        }

        int count = 0;
        for (EmploiDuTemps edt : tousLesEmplois) {
            int seancesSize = edt.getSeances().size();
            if (seancesSize > 0) {
                // On vide la liste. Grâce à orphanRemoval = true, cela supprime en BDD.
                edt.getSeances().clear(); 
                
                // Sauvegarde explicite (souvent optionnelle avec @Transactional mais plus sûre ici)
                emploiDuTempsRepository.save(edt);
                
                count += seancesSize;
                log.info("Séances supprimées pour l'EDT {}: {}", edt.getId(), seancesSize);
            }
        }
        
        log.info("Nettoyage terminé. Total séances supprimées : {}", count);
    }

    /**
     * Méthode alternative :
     * Supprime tout le contenu de la table Seance d'un coup.
     * Attention : Ne déclenche pas les événements JPA du parent (EmploiDuTemps).
     */
    public void supprimerDirectement() {
        log.info("Suppression massive directe via SeanceRepository...");
        long count = seanceRepository.count();
        
        // deleteAllInBatch est plus performant que deleteAll car il fait un seul "DELETE FROM seance"
        // au lieu de "DELETE FROM seance WHERE id=?" pour chaque ligne.
        seanceRepository.deleteAllInBatch();
        
        log.info("Terminé. {} séances ont été supprimées de la base.", count);
    }
}