package bouda.med.company.managerServices.health.sousModule;

import bouda.med.company.dao.ChapitreDao;
import bouda.med.company.dao.SousModulesDao;
import bouda.med.company.models.SousModules;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * Implémentation du service de santé pour les sous-modules.
 *
 * <p>Règle métier : à partir de la {@code start_date} d'un sous-module,
 * chaque semaine écoulée devrait correspondre à au moins un chapitre créé.
 * Si le nombre de chapitres est inférieur au nombre de semaines écoulées,
 * une alerte est retournée.</p>
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SousModuleHealthServiceImpl implements SousModuleHealthService {

    private final SousModulesDao sousModulesDao;
    private final ChapitreDao chapitreDao;

    // -------------------------------------------------------------------------
    // Public API
    // -------------------------------------------------------------------------

    @Override
    public SousModuleHealthAlert checkSousModule(String sousModuleId) {
        SousModules sousModule = sousModulesDao.findById(sousModuleId)
                .orElseThrow(() -> new NoSuchElementException(
                        "Sous-module introuvable avec l'id : " + sousModuleId));

        return evaluate(sousModule);
    }

    @Override
    public List<SousModuleHealthAlert> checkModule(String moduleId) {
        return sousModulesDao.findByModuleId(moduleId)
                .stream()
                .map(this::evaluate)
                .filter(alert -> alert != null)
                .collect(Collectors.toList());
    }

    @Override
    public List<SousModuleHealthAlert> checkProject(String projectId) {
        return sousModulesDao.findByProjectId(projectId)
                .stream()
                .map(this::evaluate)
                .filter(alert -> alert != null)
                .collect(Collectors.toList());
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    /**
     * Évalue un sous-module et retourne une alerte si le nombre de chapitres
     * créés est inférieur au nombre de semaines écoulées depuis la date de début.
     *
     * @param sousModule le sous-module à évaluer
     * @return une {@link SousModuleHealthAlert} si un problème est détecté, sinon null
     */
    private SousModuleHealthAlert evaluate(SousModules sousModule) {
        // Si la date de début n'est pas définie, on ne peut pas vérifier
        if (sousModule.getStart_date() == null) {
            return null;
        }

        int weeksElapsed = calculateWeeksElapsed(sousModule.getStart_date());

        // Avant la première semaine, rien n'est encore attendu
        if (weeksElapsed <= 0) {
            return null;
        }

        int chapitresAttendus = weeksElapsed;
        int chapitresCrees = chapitreDao.findBySousModulesId(sousModule.getId()).size();

        // Tout est en ordre
        if (chapitresCrees >= chapitresAttendus) {
            return null;
        }

        int manquants = chapitresAttendus - chapitresCrees;

        String message = String.format(
                "ALERTE : Le sous-module \"%s\" devrait avoir %d chapitre(s) " +
                "(%d semaine(s) écoulée(s) depuis le %s), mais seulement %d " +
                "chapitre(s) ont été créés. %d chapitre(s) manquant(s).",
                sousModule.getName(),
                chapitresAttendus,
                weeksElapsed,
                sousModule.getStart_date(),
                chapitresCrees,
                manquants
        );

        return SousModuleHealthAlert.builder()
                .sousModuleId(sousModule.getId())
                .sousModuleName(sousModule.getName())
                .startDate(sousModule.getStart_date())
                .weeksElapsed(weeksElapsed)
                .chapitresAttendus(chapitresAttendus)
                .chapitresCrees(chapitresCrees)
                .chapitresManquants(manquants)
                .message(message)
                .build();
    }

    /**
     * Calcule le nombre de semaines complètes écoulées depuis une date de début
     * jusqu'à aujourd'hui.
     *
     * @param startDate la date de début du sous-module
     * @return le nombre de semaines complètes écoulées (0 si la date est dans le futur)
     */
    private int calculateWeeksElapsed(Date startDate) {
        Date now = new Date();
        if (now.before(startDate)) {
            return 0;
        }
        long diffMillis = now.getTime() - startDate.getTime();
        long days = TimeUnit.MILLISECONDS.toDays(diffMillis);
        return (int) (days / 7);
    }
}
