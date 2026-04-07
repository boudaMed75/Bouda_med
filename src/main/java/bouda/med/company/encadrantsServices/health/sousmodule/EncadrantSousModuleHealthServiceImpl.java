package bouda.med.company.encadrantsServices.health.sousmodule;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import bouda.med.company.exception.AccessDeniedException;
import bouda.med.company.exceptions.ResourceNotFoundException;
import bouda.med.company.dao.ChapitreDao;
import bouda.med.company.dao.ModulesDao;
import bouda.med.company.encadrantsServices.health.sousmodule.dto.PeriodHealthDto;
import bouda.med.company.encadrantsServices.health.sousmodule.dto.SousModuleHealthDto;
import bouda.med.company.models.Chapitre;
import bouda.med.company.models.Modules;
import bouda.med.company.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
@RequiredArgsConstructor
public class EncadrantSousModuleHealthServiceImpl implements EncadrantSousModuleHealthService {

    private static final Logger log = LoggerFactory.getLogger(EncadrantSousModuleHealthServiceImpl.class);
    private final ModulesDao modulesDao;
    private final ChapitreDao chapitreDao;
    private final SecurityUtils securityUtils;

    @Override
    @Transactional(readOnly = true)
    public List<SousModuleHealthDto> getSousModuleHealthByProject(String projectId) {
        String currentUserId = securityUtils.getCurrentUserIdOrThrow();

        // Fetch sub-modules (child modules) belonging to the project
        List<Modules> projectSousModules = modulesDao.findByProjetProjectID(projectId)
                .stream()
                .filter(m -> Boolean.TRUE.equals(m.getIs_sub_module()))
                .collect(Collectors.toList());

        List<Modules> encadrantSousModules = projectSousModules.stream()
                .filter(sm -> {
                    if (sm.getParentModule() != null && sm.getParentModule().getEncadrant() != null) {
                        return sm.getParentModule().getEncadrant().getId().equals(currentUserId);
                    }
                    // Also check encadrant directly on the sub-module
                    if (sm.getEncadrant() != null) {
                        return sm.getEncadrant().getId().equals(currentUserId);
                    }
                    return false;
                })
                .collect(Collectors.toList());

        List<SousModuleHealthDto> healthReport = new ArrayList<>();

        for (Modules sm : encadrantSousModules) {
            if (sm.getStart_date() == null) {
                log.warn("SousModule {} ({}) a une date de début nulle. Ignoré.", sm.getName(), sm.getId());
                continue;
            }

            LocalDateTime startDateTime = sm.getStart_date().toInstant().atZone(ZoneId.systemDefault())
                    .toLocalDateTime();
            LocalDateTime endDateTime = sm.getEnd_date() != null
                    ? sm.getEnd_date().toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime()
                    : LocalDateTime.now().plusYears(1); // Fallback si pas de date de fin

            // List of Chapters for this Sous-Module
            List<Chapitre> chapitres = chapitreDao.findByModuleId(sm.getId());

            List<PeriodHealthDto> periods = generatePeriods(startDateTime, endDateTime, chapitres);

            // Un sous-module est en bonne santé si TOUTES ses périodes passées/actuelles
            // ont au moins un chapitre
            // Modifié: ne pas prendre en considération l'importance de trouver un chapitre
            // par 2 semaines.
            boolean isHealthy = true;
            /*
             * for (PeriodHealthDto period : periods) {
             * if (!period.isHasChapter() &&
             * period.getStartDate().isBefore(LocalDateTime.now())) {
             * isHealthy = false;
             * break;
             * }
             * }
             */

            // Si la date limite est dans le futur et qu'aucune période n'est encore passée,
            // on considère sain par défaut
            if (periods.isEmpty()) {
                isHealthy = true;
            }

            SousModuleHealthDto dto = SousModuleHealthDto.builder()
                    .sousModuleId(sm.getId())
                    .sousModuleName(sm.getName())
                    .startDate(startDateTime)
                    .endDate(endDateTime)
                    .isHealthy(isHealthy)
                    .periods(periods)
                    .build();

            healthReport.add(dto);
        }

        return healthReport;
    }

    @Override
    @Transactional(readOnly = true)
    public SousModuleHealthDto getSousModuleHealthById(String sousModuleId) {
        String currentUserId = securityUtils.getCurrentUserIdOrThrow();

        Modules sm = modulesDao.findById(sousModuleId)
                .orElseThrow(() -> new ResourceNotFoundException("Module", sousModuleId,
                        "Module non trouvé avec l'id: " + sousModuleId));

        if (sm.getEncadrant() == null || !sm.getEncadrant().getId().equals(currentUserId)) {
            // Also check via parent
            boolean hasAccess = sm.getParentModule() != null &&
                    sm.getParentModule().getEncadrant() != null &&
                    sm.getParentModule().getEncadrant().getId().equals(currentUserId);
            if (!hasAccess) {
                throw new AccessDeniedException("Vous n'avez pas l'autorisation d'accéder à ce module.");
            }
        }

        if (sm.getStart_date() == null) {
            log.warn("SousModule {} ({}) a une date de début nulle.", sm.getName(), sm.getId());
        }

        LocalDateTime startDateTime = sm.getStart_date() != null
                ? sm.getStart_date().toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime()
                : LocalDateTime.now();

        LocalDateTime endDateTime = sm.getEnd_date() != null
                ? sm.getEnd_date().toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime()
                : LocalDateTime.now().plusYears(1); // Fallback si pas de date de fin

        // List of Chapters for this Sous-Module
        List<Chapitre> chapitres = chapitreDao.findByModuleId(sm.getId());

        List<PeriodHealthDto> periods = generatePeriods(startDateTime, endDateTime, chapitres);

        // Un sous-module est en bonne santé si TOUTES ses périodes passées/actuelles
        // ont au moins un chapitre
        // Modifié: ne pas prendre en considération l'importance de trouver un chapitre
        // par 2 semaines.
        boolean isHealthy = true;

        // Si la date limite est dans le futur et qu'aucune période n'est encore passée,
        // on considère sain par défaut
        if (periods.isEmpty()) {
            isHealthy = true;
        }

        return SousModuleHealthDto.builder()
                .sousModuleId(sm.getId())
                .sousModuleName(sm.getName())
                .startDate(startDateTime)
                .endDate(endDateTime)
                .isHealthy(isHealthy)
                .periods(periods)
                .build();
    }

    private List<PeriodHealthDto> generatePeriods(LocalDateTime moduleStart, LocalDateTime moduleEnd,
            List<Chapitre> chapitres) {
        List<PeriodHealthDto> periods = new ArrayList<>();
        LocalDateTime currentStart = moduleStart;
        int periodCounter = 1;

        LocalDateTime limitDate = LocalDateTime.now();
        if (moduleEnd.isBefore(limitDate)) {
            limitDate = moduleEnd;
        }

        while (currentStart.isBefore(limitDate)) {
            LocalDateTime currentEnd = currentStart.plusDays(14);

            // Si la période de 14 jours dépasse la Date de Fin, on coupe à la date finale
            if (currentEnd.isAfter(moduleEnd)) {
                currentEnd = moduleEnd;
            }

            // Vérifier s'il y a un chapitre créé durant cette période
            final LocalDateTime pStart = currentStart;
            final LocalDateTime pEnd = currentEnd;
            boolean hasChapitreDansPeriode = chapitres.stream()
                    .anyMatch(c -> {
                        LocalDateTime createdDate = c.getCreatedDate();
                        if (createdDate == null)
                            return false;
                        // Inclusif au debut, exclusif à la fin (ou inclusif selon besoin métier)
                        return !createdDate.isBefore(pStart) && createdDate.isBefore(pEnd);
                    });

            periods.add(PeriodHealthDto.builder()
                    .periodNumber(periodCounter)
                    .startDate(pStart)
                    .endDate(pEnd)
                    .hasChapter(hasChapitreDansPeriode)
                    .build());

            currentStart = currentEnd;
            periodCounter++;

            // Break loop if we reached module end to avoid infinite tiny periods
            if (currentStart.isEqual(moduleEnd) || currentStart.isAfter(moduleEnd)) {
                break;
            }
        }

        return periods;
    }
}
