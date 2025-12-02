package bouda.med.company.services.Renion;

import bouda.med.company.dao.RenionDao;
import bouda.med.company.dao.ProjetDao;
import bouda.med.company.models.Projet;
import bouda.med.company.models.Renion;
import bouda.med.company.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * Service pour la génération automatique des réunions lors de la création de projets
 * Suit le pattern API: DAO → Service → Controller avec sécurité appropriée
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AutomaticMeetingGenerationService {

    private final RenionDao renionDao;
    private final ProjetDao projetDao;
    private final SecurityUtils securityUtils;

    /**
     * Génère automatiquement toutes les réunions pour un projet lors de sa création
     * @param projet Le projet pour lequel générer les réunions
     * @return Liste des réunions créées
     */
    @Transactional
    public List<Renion> generateProjectMeetings(Projet projet) {
        String currentUserId = securityUtils.getCurrentUserIdOrThrow();
        log.info("Génération automatique des réunions pour le projet {} par l'utilisateur {}", 
                projet.getProjectID(), currentUserId);

        List<Renion> generatedMeetings = new ArrayList<>();

        try {
            // 1. Créer la réunion de lancement (vide, à remplir ultérieurement)
            Renion launchMeeting = createLaunchMeeting(projet);
            generatedMeetings.add(launchMeeting);

            // 2. Générer les réunions mensuelles sur le premier samedi de chaque mois
            List<Renion> monthlyMeetings = generateMonthlyMeetings(projet);
            generatedMeetings.addAll(monthlyMeetings);

            // 3. Créer la réunion de clôture
            Renion closingMeeting = createClosingMeeting(projet);
            generatedMeetings.add(closingMeeting);

            // 4. Sauvegarder les réunions mensuelles d'abord (pas de référence directe depuis Projet)
            List<Renion> savedMonthlyMeetings = renionDao.saveAll(monthlyMeetings);

            // 5. Mettre à jour les références dans le projet (les réunions de lancement/clôture seront sauvegardées par cascade)
            updateProjectMeetingReferences(projet, launchMeeting, closingMeeting);
            
            // 6. Retourner toutes les réunions (celles sauvegardées manuellement + celles par cascade)
            List<Renion> allSavedMeetings = new ArrayList<>();
            allSavedMeetings.add(launchMeeting);
            allSavedMeetings.addAll(savedMonthlyMeetings);
            allSavedMeetings.add(closingMeeting);

            log.info("Générées {} réunions pour le projet {}", allSavedMeetings.size(), projet.getProjectID());
            return allSavedMeetings;

        } catch (Exception e) {
            log.error("Erreur lors de la génération des réunions pour le projet {}", projet.getProjectID(), e);
            throw new RuntimeException("Erreur lors de la génération automatique des réunions", e);
        }
    }

    /**
     * Crée la réunion de lancement du projet (vide, à remplir ultérieurement)
     */
    private Renion createLaunchMeeting(Projet projet) {
        return Renion.builder()
                .titre("Réunion de Lancement - " + projet.getName())
                .type(Renion.TypeReunion.LANCEMENT_PROJET)
                .statut(Renion.StatutReunion.PLANIFIEE)
                .date(projet.getStart_date()) // Même date que le début du projet
                .dateHeure(LocalTime.of(9, 0)) // 9h00 par défaut
                .lieu("À définir") // Lieu à remplir ultérieurement
                .projetRenion(projet)
                .compteRenduFait(false)
                .build();
    }

    /**
     * Génère toutes les réunions mensuelles sur le premier samedi de chaque mois
     */
    private List<Renion> generateMonthlyMeetings(Projet projet) {
        List<Renion> monthlyMeetings = new ArrayList<>();

        LocalDate startDate = convertToLocalDate(projet.getStart_date());
        LocalDate endDate = convertToLocalDate(projet.getEnd_date());

        // Commencer au mois suivant le début du projet
        LocalDate currentDate = startDate.withDayOfMonth(1).plusMonths(1);

        int meetingCounter = 1;
        while (currentDate.isBefore(endDate) || currentDate.isEqual(endDate.withDayOfMonth(1))) {
            // Trouver le premier samedi du mois
            LocalDate firstSaturday = findFirstSaturdayOfMonth(currentDate);

            // Vérifier que le premier samedi est dans la période du projet
            if ((firstSaturday.isAfter(startDate) || firstSaturday.isEqual(startDate)) && 
                (firstSaturday.isBefore(endDate) || firstSaturday.isEqual(endDate))) {

                Date meetingDate = convertToDate(firstSaturday);
                
                Renion monthlyMeeting = Renion.builder()
                        .titre("Réunion Mensuelle #" + meetingCounter + " - " + projet.getName())
                        .type(Renion.TypeReunion.MENSUELLE)
                        .statut(Renion.StatutReunion.PLANIFIEE)
                        .date(meetingDate)
                        .dateHeure(LocalTime.of(10, 0)) // 10h00 par défaut
                        .lieu("Salle de réunion") // Lieu par défaut
                        .projetRenion(projet)
                        .compteRenduFait(false)
                        .build();

                monthlyMeetings.add(monthlyMeeting);
                meetingCounter++;

                log.debug("Réunion mensuelle générée pour le {} (premier samedi du mois)", firstSaturday);
            }

            // Passer au mois suivant
            currentDate = currentDate.plusMonths(1);
        }

        log.info("Générées {} réunions mensuelles pour le projet {}", monthlyMeetings.size(), projet.getProjectID());
        return monthlyMeetings;
    }

    /**
     * Crée la réunion de clôture du projet
     */
    private Renion createClosingMeeting(Projet projet) {
        return Renion.builder()
                .titre("Réunion de Clôture - " + projet.getName())
                .type(Renion.TypeReunion.FIN_PROJET)
                .statut(Renion.StatutReunion.PLANIFIEE)
                .date(projet.getEnd_date()) // Même date que la fin du projet
                .dateHeure(LocalTime.of(14, 0)) // 14h00 par défaut
                .lieu("À définir") // Lieu à remplir ultérieurement
                .projetRenion(projet)
                .compteRenduFait(false)
                .build();
    }

    /**
     * Met à jour les références de réunions dans le projet
     * Les réunions seront automatiquement persistées grâce au cascade
     */
    private void updateProjectMeetingReferences(Projet projet, Renion launchMeeting, Renion closingMeeting) {
        projet.setReunionLancement(launchMeeting);
        projet.setReunionCloture(closingMeeting);
        projetDao.save(projet); // Les réunions seront automatiquement sauvegardées par cascade
        
        log.debug("Références de réunions mises à jour pour le projet {} avec cascade automatique", projet.getProjectID());
    }

    /**
     * Trouve le premier samedi d'un mois donné
     */
    private LocalDate findFirstSaturdayOfMonth(LocalDate date) {
        LocalDate firstDayOfMonth = date.withDayOfMonth(1);
        return firstDayOfMonth.with(TemporalAdjusters.firstInMonth(java.time.DayOfWeek.SATURDAY));
    }

    /**
     * Convertit une Date en LocalDate
     */
    private LocalDate convertToLocalDate(Date date) {
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    /**
     * Convertit une LocalDate en Date
     */
    private Date convertToDate(LocalDate localDate) {
        return Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    /**
     * Régénère les réunions mensuelles si les dates du projet changent
     */
    @Transactional
    public void regenerateMonthlyMeetingsIfNeeded(Projet projet, Date oldStartDate, Date oldEndDate) {
        // Vérifier si les dates ont changé
        if (!projet.getStart_date().equals(oldStartDate) || !projet.getEnd_date().equals(oldEndDate)) {
            log.info("Dates du projet {} modifiées, régénération des réunions mensuelles", projet.getProjectID());

            // Supprimer les anciennes réunions mensuelles
            renionDao.deleteByProjetRenionAndType(projet, Renion.TypeReunion.MENSUELLE);

            // Régénérer les nouvelles réunions mensuelles
            List<Renion> newMonthlyMeetings = generateMonthlyMeetings(projet);
            renionDao.saveAll(newMonthlyMeetings);

            log.info("Régénérées {} nouvelles réunions mensuelles pour le projet {}", 
                    newMonthlyMeetings.size(), projet.getProjectID());
        }
    }

    /**
     * Obtient un résumé des réunions générées pour un projet
     */
    public ProjectMeetingSummary getMeetingSummary(String projectId) {
        Projet projet = projetDao.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Projet non trouvé"));

        List<Renion> allMeetings = renionDao.findByProjetRenion(projet);
        
        long launchMeetings = allMeetings.stream()
                .filter(r -> r.getType() == Renion.TypeReunion.LANCEMENT_PROJET)
                .count();
        
        long monthlyMeetings = allMeetings.stream()
                .filter(r -> r.getType() == Renion.TypeReunion.MENSUELLE)
                .count();
        
        long closingMeetings = allMeetings.stream()
                .filter(r -> r.getType() == Renion.TypeReunion.FIN_PROJET)
                .count();

        return ProjectMeetingSummary.builder()
                .projectId(projectId)
                .projectName(projet.getName())
                .totalMeetings(allMeetings.size())
                .launchMeetings((int) launchMeetings)
                .monthlyMeetings((int) monthlyMeetings)
                .closingMeetings((int) closingMeetings)
                .meetings(allMeetings)
                .build();
    }

    /**
     * DTO pour le résumé des réunions d'un projet
     */
    public static class ProjectMeetingSummary {
        private String projectId;
        private String projectName;
        private int totalMeetings;
        private int launchMeetings;
        private int monthlyMeetings;
        private int closingMeetings;
        private List<Renion> meetings;

        public static ProjectMeetingSummaryBuilder builder() {
            return new ProjectMeetingSummaryBuilder();
        }

        public static class ProjectMeetingSummaryBuilder {
            private String projectId;
            private String projectName;
            private int totalMeetings;
            private int launchMeetings;
            private int monthlyMeetings;
            private int closingMeetings;
            private List<Renion> meetings;

            public ProjectMeetingSummaryBuilder projectId(String projectId) {
                this.projectId = projectId;
                return this;
            }

            public ProjectMeetingSummaryBuilder projectName(String projectName) {
                this.projectName = projectName;
                return this;
            }

            public ProjectMeetingSummaryBuilder totalMeetings(int totalMeetings) {
                this.totalMeetings = totalMeetings;
                return this;
            }

            public ProjectMeetingSummaryBuilder launchMeetings(int launchMeetings) {
                this.launchMeetings = launchMeetings;
                return this;
            }

            public ProjectMeetingSummaryBuilder monthlyMeetings(int monthlyMeetings) {
                this.monthlyMeetings = monthlyMeetings;
                return this;
            }

            public ProjectMeetingSummaryBuilder closingMeetings(int closingMeetings) {
                this.closingMeetings = closingMeetings;
                return this;
            }

            public ProjectMeetingSummaryBuilder meetings(List<Renion> meetings) {
                this.meetings = meetings;
                return this;
            }

            public ProjectMeetingSummary build() {
                ProjectMeetingSummary summary = new ProjectMeetingSummary();
                summary.projectId = this.projectId;
                summary.projectName = this.projectName;
                summary.totalMeetings = this.totalMeetings;
                summary.launchMeetings = this.launchMeetings;
                summary.monthlyMeetings = this.monthlyMeetings;
                summary.closingMeetings = this.closingMeetings;
                summary.meetings = this.meetings;
                return summary;
            }
        }

        // Getters
        public String getProjectId() { return projectId; }
        public String getProjectName() { return projectName; }
        public int getTotalMeetings() { return totalMeetings; }
        public int getLaunchMeetings() { return launchMeetings; }
        public int getMonthlyMeetings() { return monthlyMeetings; }
        public int getClosingMeetings() { return closingMeetings; }
        public List<Renion> getMeetings() { return meetings; }
    }
}