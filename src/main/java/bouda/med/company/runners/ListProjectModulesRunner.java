package bouda.med.company.runners;

import bouda.med.company.dao.ModulesDao;
import bouda.med.company.models.Modules;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * CommandLineRunner pour lister tous les modules (avec leurs IDs)
 * pour le projet PROJ-1771094627852.
 */
@Component
@AllArgsConstructor
@Slf4j
public class ListProjectModulesRunner implements CommandLineRunner {

    private final ModulesDao modulesDao;
    
    // Vous pouvez changer cet ID au besoin
    private static final String TARGET_PROJECT_ID = "PROJ-1771094627852";

    @Override
    public void run(String... args) throws Exception {
        log.info("========== DÉBUT DE LA LECTURE DES MODULES DU PROJET {} ==========", TARGET_PROJECT_ID);

        List<Modules> modules = modulesDao.findByProjetProjectID(TARGET_PROJECT_ID);

        if (modules.isEmpty()) {
            log.info("Aucun module trouvé pour le projet {}", TARGET_PROJECT_ID);
        } else {
            log.info("Nombre de modules trouvés : {}", modules.size());
            log.info("------------------------------------------------------------------------");
            log.info(String.format("%-40s | %s", "ID DU MODULE", "NOM DU MODULE"));
            log.info("------------------------------------------------------------------------");
            
            for (Modules module : modules) {
                log.info(String.format("%-40s | %s", module.getId(), module.getName()));
            }
            log.info("------------------------------------------------------------------------");
        }

        log.info("========== FIN DE LA LECTURE DES MODULES ==========");
    }
}
