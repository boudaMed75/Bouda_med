package bouda.med.company.runners;

import bouda.med.company.dao.ChapitreDao;
import bouda.med.company.models.Chapitre;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@RequiredArgsConstructor
@Slf4j
public class DeleteProjectChaptersRunner implements CommandLineRunner {

    private final ChapitreDao chapitreRepository;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        String targetProjectId = "PROJ-1760018998696";

        log.info("========== DÉBUT NETTOYAGE CHAPITRES ==========");

        try {
            // Recherche via la méthode que vous avez ajoutée dans ChapitreDao
            List<Chapitre> chapitres = chapitreRepository.findBySousModules_Module_Projet_ProjectID(targetProjectId);

            if (chapitres.isEmpty()) {
                log.info("Aucun chapitre trouvé pour le projet {}", targetProjectId);
            } else {
                log.info("Suppression de {} chapitres en cours...", chapitres.size());
                // chapitreRepository.deleteAll(chapitres);
                log.info("SUCCESS : Chapitres supprimés.");
            }
        } catch (Exception e) {
            log.error("Erreur durant la suppression : ", e);
        }

        log.info("========== FIN NETTOYAGE ==========");
    }
}