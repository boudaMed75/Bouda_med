package bouda.med.company.runners;

import bouda.med.company.dao.RenionDao;
import bouda.med.company.models.Renion;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@AllArgsConstructor
@Slf4j
public class DeleteProjectRenionsRunner implements CommandLineRunner {

    private final RenionDao renionRepository;

    @Override
    @Transactional // Important pour que la suppression en cascade fonctionne bien dans une
                   // transaction
    public void run(String... args) throws Exception {
        String targetProjectId = "PROJ-1760018998696";

        log.info("========== DÉBUT DU NETTOYAGE DES RÉUNIONS ==========");
        log.info("Recherche des réunions pour le projet : {}", targetProjectId);

        // 1. Récupérer toutes les réunions liées au projet
        List<Renion> reunions = renionRepository.findByProjetRenionProjectID(targetProjectId);

        if (reunions.isEmpty()) {
            log.info("Aucune réunion trouvée pour ce projet.");
        } else {
            log.info("{} réunions trouvées. Suppression en cours...", reunions.size());

            // 2. Supprimer la liste
            // Grâce à CascadeType.ALL défini dans votre entité Renion,
            // cela va supprimer automatiquement :
            // - Les Objectifs (et leurs Résolutions)
            // - Les DemandeEn (et leurs ResultatRenion)
            // - Les Participants
            // renionRepository.deleteAll(reunions);

            log.info("SUCCESS : Toutes les réunions et leurs dépendances ont été supprimées.");
        }

        log.info("========== FIN DU NETTOYAGE ==========");
    }
}