package bouda.med.company.managerServices.health.tp;

import bouda.med.company.dao.SousModulesDao;
import bouda.med.company.dao.TravauxPratiquesDao;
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
 * Implémentation du service de santé pour les Travaux Pratiques (TP).
 *
 * <p>Règle métier : à partir de la {@code start_date} d'un sous-module,
 * chaque semaine écoulée (jusqu'à la date d'aujourd'hui, ou la date de fin
 * si le sous-module est terminé) devrait correspondre à au moins un TP créé.
 * Si le nombre de TPs est inférieur, une alerte est retournée.</p>
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TpHealthServiceImpl implements TpHealthService {

    private final SousModulesDao sousModulesDao;
    private final TravauxPratiquesDao travauxPratiquesDao;

    // -------------------------------------------------------------------------
    // Public API
    // -------------------------------------------------------------------------

    @Override
    public TpHealthAlert checkSousModule(String sousModuleId) {
        SousModules sousModule = sousModulesDao.findById(sousModuleId)
                .orElseThrow(() -> new NoSuchElementException(
                        "Sous-module introuvable avec l'id : " + sousModuleId));

        return evaluate(sousModule);
    }

    @Override
    public List<TpHealthAlert> checkModule(String moduleId) {
        return sousModulesDao.findByModuleId(moduleId)
                .stream()
                .map(this::evaluate)
                .filter(alert -> alert != null)
                .collect(Collectors.toList());
    }

    @Override
    public List<TpHealthAlert> checkProject(String projectId) {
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
     * Évalue un sous-module et retourne une alerte si le nombre de TPs
     * attendus (selon la durée écoulée en semaines) n'est pas atteint.
     *
     * @param sousModule le sous-module à évaluer
     * @return une {@link TpHealthAlert} si un déficit est détecté, sinon null
     */
    private TpHealthAlert evaluate(SousModules sousModule) {
        // Impossible de calculer si la date de début n'est pas définie
        if (sousModule.getStart_date() == null) {
            return null;
        }

        int weeksElapsed = calculateWeeksElapsed(sousModule.getStart_date(), sousModule.getEnd_date());

        // Avant la première semaine complète, aucun TP n'est obligatoirement attendu
        if (weeksElapsed <= 0) {
            return null;
        }

        int tpsAttendus = weeksElapsed;
        int tpsCrees = travauxPratiquesDao.findBySousModulesId(sousModule.getId()).size();

        // Tout est en ordre
        if (tpsCrees >= tpsAttendus) {
            return null;
        }

        int manquants = tpsAttendus - tpsCrees;

        String message = String.format(
                "ALERTE : Le sous-module \"%s\" devrait avoir au moins %d TP(s) " +
                "(%d semaine(s) écoulée(s) depuis le %s), mais seulement %d " +
                "TP(s) ont été créés. Il manque %d TP(s).",
                sousModule.getName(),
                tpsAttendus,
                weeksElapsed,
                sousModule.getStart_date(),
                tpsCrees,
                manquants
        );

        return TpHealthAlert.builder()
                .sousModuleId(sousModule.getId())
                .sousModuleName(sousModule.getName())
                .startDate(sousModule.getStart_date())
                .endDate(sousModule.getEnd_date())
                .weeksElapsed(weeksElapsed)
                .tpsAttendus(tpsAttendus)
                .tpsCrees(tpsCrees)
                .tpsManquants(manquants)
                .message(message)
                .build();
    }

    /**
     * Calcule le nombre de semaines complètes écoulées depuis une date de début
     * jusqu'à aujourd'hui ou à la date de fin (si elle est passée).
     *
     * @param startDate la date de début du sous-module
     * @param endDate la date de fin du sous-module (peut être null)
     * @return le nombre de semaines écoulées (0 si la date est dans le futur)
     */
    private int calculateWeeksElapsed(Date startDate, Date endDate) {
        Date now = new Date();
        
        // Si la date d'aujourd'hui est avant la date de début, 0 semaine écoulée
        if (now.before(startDate)) {
            return 0;
        }
        
        // La date de fin borne le calcul : une fois terminé, on n'ajoute plus de semaines
        Date referenceDate = now;
        if (endDate != null && now.after(endDate)) {
            referenceDate = endDate;
        }

        long diffMillis = referenceDate.getTime() - startDate.getTime();
        long days = TimeUnit.MILLISECONDS.toDays(diffMillis);
        
        // On retourne le nombre entier de semaines (chaque bloc de 7 jours)
        return (int) (days / 7);
    }
}
