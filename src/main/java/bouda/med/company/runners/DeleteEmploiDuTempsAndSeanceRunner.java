package bouda.med.company.runners;

import bouda.med.company.repositories.EmploiDuTempsRepository;
import bouda.med.company.repositories.SeanceRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * CommandLineRunner pour supprimer automatiquement tous les emploi du temps
 * et les séances.
 * Attention: ce runner s'exécute au démarrage si l'annotation @Component est présente.
 */
@Component
@AllArgsConstructor
@Slf4j
public class DeleteEmploiDuTempsAndSeanceRunner implements CommandLineRunner {

    private final EmploiDuTempsRepository emploiDuTempsRepository;
    private final SeanceRepository seanceRepository;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        log.info("========== DÉBUT DE LA SUPPRESSION DE TOUS LES EMPLOIS DU TEMPS ET SÉANCES ==========");

        // Suppression des séances en premier pour éviter les problèmes de contraintes de clé étrangère
        log.info("Suppression de toutes les séances...");
        seanceRepository.deleteAll();
        log.info("Séances supprimées avec succès.");

        // Suppression des emplois du temps
        log.info("Suppression de tous les emplois du temps...");
        emploiDuTempsRepository.deleteAll();
        log.info("Emplois du temps supprimés avec succès.");

        log.info("========== FIN DE LA SUPPRESSION ==========");
    }
}
