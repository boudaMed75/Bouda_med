// package bouda.med.company.encadrantsServices.perfermanceService;

// import java.time.DayOfWeek;
// import java.time.LocalDate;
// import java.time.LocalDateTime;
// import java.util.ArrayList;
// import java.util.HashMap;
// import java.util.List;
// import java.util.Map;
// import java.util.stream.Collectors;

// import org.springframework.stereotype.Service;

// import bouda.med.company.DTO.perfermance.ModulePerformanceStats;
// import bouda.med.company.DTO.perfermance.PerformanceTrends;
// import bouda.med.company.DTO.perfermance.ProjectPerformanceStats;
// import bouda.med.company.DTO.perfermance.UserPerformanceStats;
// import bouda.med.company.DTO.perfermance.WeeklyComparison;
// import bouda.med.company.DTO.perfermance.WeeklyStats;
// import bouda.med.company.DTO.perfermance.WeeklyTrend;
// import bouda.med.company.dao.ChapitreDao;
// import bouda.med.company.dao.ModulesDao;
// import bouda.med.company.dao.SousModuleDao;
// import bouda.med.company.dao.TachesDao;
// import bouda.med.company.models.Modules;
// import bouda.med.company.models.SousModules;
// import bouda.med.company.models.Taches;
// import lombok.RequiredArgsConstructor;
// import lombok.extern.slf4j.Slf4j;

// @Service
// @RequiredArgsConstructor
// @Slf4j
// public class PerformanceAnalysisService {
    
//     private final TachesDao tacheRepository;
//     private final ChapitreDao chapitreRepository;
//     private final SousModuleDao sousModuleRepository;
//     private final ModulesDao moduleRepository;
    
//     private static final int OBJECTIF_HEBDOMADAIRE_DEFAULT = 5;
//     private static final int OBJECTIF_MENSUEL_DEFAULT = 20;
    
//     /**
//      * Analyse complète des performances d'un utilisateur sur une période donnée
//      * @param userId ID de l'utilisateur
//      * @param startDate Date de début de la période
//      * @param endDate Date de fin de la période
//      * @return UserPerformanceStats contenant toutes les métriques utilisateur
//      */
//     public UserPerformanceStats analysePerformanceUtilisateur(String userId, LocalDateTime startDate, LocalDateTime endDate) {
//         try {
//             log.info("Analyse des performances pour l'utilisateur {} du {} au {}", userId, startDate, endDate);
            
//             List<Taches> tachesCompletees = tacheRepository.findByUserIdAndDateValidationBetween(userId, startDate, endDate);
            
//             return UserPerformanceStats.builder()
//                 .userId(userId)
//                 .totalTachesCompletees(tachesCompletees.size())
//                 .moyenneQuotidienne(calculateMoyenneQuotidienne(tachesCompletees, startDate, endDate))
//                 .tachesParJour(groupTachesByDate(tachesCompletees))
//                 .tachesParChapitre(groupTachesByChapitre(tachesCompletees))
//                 .tachesParSousModule(groupTachesBySousModule(tachesCompletees))
//                 .periodeDebut(startDate)
//                 .periodeFin(endDate)
//                 .build();
                
//         } catch (Exception e) {
//             log.error("Erreur lors de l'analyse des performances utilisateur {}: {}", userId, e.getMessage());
//             return createEmptyUserPerformanceStats(userId, startDate, endDate);
//         }
//     }
    
//     /**
//      * Analyse des performances globales d'un projet
//      * @param projetId ID du projet
//      * @return ProjectPerformanceStats avec les métriques du projet
//      */
//     public ProjectPerformanceStats analysePerformanceProjet(String projetId) {
//         try {
//             log.info("Analyse des performances du projet {}", projetId);
            
//             List<Taches> toutesTaches = tacheRepository.findByProjetId(projetId);
//             List<Taches> tachesCompletees = toutesTaches.stream()
//                 .filter(tache -> Boolean.TRUE.equals(tache.getCompleted()))
//                 .collect(Collectors.toList());
            
//             return ProjectPerformanceStats.builder()
//                 .projetId(projetId)
//                 .totalTaches(toutesTaches.size())
//                 .tachesCompletees(tachesCompletees.size())
//                 .tauxCompletion(calculateTauxCompletion(toutesTaches.size(), tachesCompletees.size()))
//                 .avancementParModule(calculateAvancementParModule(projetId))
//                 .avancementParSousModule(calculateAvancementParSousModule(projetId))
//                 .dernieresTachesCompletees(getDernieresTachesCompletees(projetId, 10))
//                 .build();
                
//         } catch (Exception e) {
//             log.error("Erreur lors de l'analyse des performances du projet {}: {}", projetId, e.getMessage());
//             return createEmptyProjectPerformanceStats(projetId);
//         }
//     }
    
//     /**
//      * Analyse des performances d'un module spécifique
//      * @param moduleId ID du module
//      * @return ModulePerformanceStats avec les métriques du module
//      */
//     public ModulePerformanceStats analysePerformanceModule(String moduleId) {
//         try {
//             log.info("Analyse des performances du module {}", moduleId);
            
//             List<Taches> tachesModule = tacheRepository.findByModuleId(moduleId);
//             int tachesCompletees = (int) tachesModule.stream()
//                 .filter(tache -> Boolean.TRUE.equals(tache.getCompleted()))
//                 .count();
            
//             return ModulePerformanceStats.builder()
//                 .moduleId(moduleId)
//                 .totalTaches(tachesModule.size())
//                 .tachesCompletees(tachesCompletees)
//                 .tauxCompletion(calculateTauxCompletion(tachesModule.size(), tachesCompletees))
//                 .tachesParSousModule(calculateTachesParSousModuleInModule(moduleId))
//                 .build();
                
//         } catch (Exception e) {
//             log.error("Erreur lors de l'analyse des performances du module {}: {}", moduleId, e.getMessage());
//             return createEmptyModulePerformanceStats(moduleId);
//         }
//     }
    
//     /**
//      * Statistiques hebdomadaires pour un utilisateur
//      * @param userId ID de l'utilisateur
//      * @return WeeklyStats avec les métriques de la semaine courante
//      */
//     public WeeklyStats getWeeklyStats(String userId) {
//         try {
//             log.info("Calcul des statistiques hebdomadaires pour l'utilisateur {}", userId);
            
//             LocalDateTime[] weekBounds = getCurrentWeekBounds();
//             LocalDateTime startOfWeek = weekBounds[0];
//             LocalDateTime endOfWeek = weekBounds[1];
            
//             List<Taches> tachesSemaine = tacheRepository.findByUserIdAndDateValidationBetween(
//                 userId, startOfWeek, endOfWeek);
            
//             return WeeklyStats.builder()
//                 .userId(userId)
//                 .tachesCetteSemaine(tachesSemaine.size())
//                 .tachesParJour(groupTachesByDate(tachesSemaine))
//                 .objectifAtteint(tachesSemaine.size() >= OBJECTIF_HEBDOMADAIRE_DEFAULT)
//                 .comparaisonSemainePrecedente(compareWithPreviousWeek(userId))
//                 .build();
                
//         } catch (Exception e) {
//             log.error("Erreur lors du calcul des statistiques hebdomadaires pour {}: {}", userId, e.getMessage());
//             return createEmptyWeeklyStats(userId);
//         }
//     }
    
//     /**
//      * Analyse des tendances de performance sur plusieurs semaines
//      * @param userId ID de l'utilisateur
//      * @param numberOfWeeks Nombre de semaines à analyser
//      * @return PerformanceTrends avec l'analyse des tendances
//      */
//     public PerformanceTrends analyseTendances(String userId, int numberOfWeeks) {
//         try {
//             log.info("Analyse des tendances pour l'utilisateur {} sur {} semaines", userId, numberOfWeeks);
            
//             List<WeeklyTrend> trends = calculateWeeklyTrends(userId, numberOfWeeks);
            
//             return PerformanceTrends.builder()
//                 .userId(userId)
//                 .tendancesHebdomadaires(trends)
//                 .moyenneMensuelle(calculateMoyenneMensuelle(trends))
//                 .tendanceGenerale(analyzeGeneralTrend(trends))
//                 .build();
                
//         } catch (Exception e) {
//             log.error("Erreur lors de l'analyse des tendances pour {}: {}", userId, e.getMessage());
//             return createEmptyPerformanceTrends(userId);
//         }
//     }
    
//     /**
//      * Dashboard complet des performances d'un utilisateur
//      * @param userId ID de l'utilisateur
//      * @return Map contenant toutes les statistiques du dashboard
//      */
//     public Map<String, Object> getDashboardComplet(String userId) {
//         try {
//             log.info("Génération du dashboard complet pour l'utilisateur {}", userId);
            
//             Map<String, Object> dashboard = new HashMap<>();
            
//             // Statistiques de la semaine courante
//             dashboard.put("weeklyStats", getWeeklyStats(userId));
            
//             // Tendances sur les 8 dernières semaines
//             dashboard.put("trends", analyseTendances(userId, 8));
            
//             // Performances du mois courant
//             LocalDateTime[] monthBounds = getCurrentMonthBounds();
//             dashboard.put("monthlyStats", analysePerformanceUtilisateur(userId, monthBounds[0], monthBounds[1]));
            
//             // Objectifs et réalisations
//             dashboard.put("objectifs", calculateObjectifsRealisations(userId));
            
//             // Analyses supplémentaires
//             dashboard.put("productiviteParJour", getProductiviteParJourSemaine(userId));
//             dashboard.put("performanceParPeriode", getPerformanceParMomentJournee(userId));
            
//             return dashboard;
            
//         } catch (Exception e) {
//             log.error("Erreur lors de la génération du dashboard pour {}: {}", userId, e.getMessage());
//             return new HashMap<>();
//         }
//     }
    
//     // ===================== MÉTHODES UTILITAIRES PRIVÉES =====================
    
//     /**
//      * Calcule la moyenne quotidienne de tâches sur une période
//      */
//     private double calculateMoyenneQuotidienne(List<Taches> taches, LocalDateTime startDate, LocalDateTime endDate) {
//         if (taches.isEmpty()) return 0.0;
        
//         long joursOuvrables = calculateJoursOuvrables(startDate, endDate);
//         return joursOuvrables > 0 ? (double) taches.size() / joursOuvrables : 0.0;
//     }
    
//     /**
//      * Groupe les tâches par date de validation
//      */
//     private Map<LocalDate, Long> groupTachesByDate(List<Taches> taches) {
//         return taches.stream()
//             .filter(tache -> tache.getDateValidation() != null)
//             .collect(Collectors.groupingBy(
//                 tache -> tache.getDateValidation().toLocalDate(),
//                 Collectors.counting()
//             ));
//     }
    
//     /**
//      * Groupe les tâches par chapitre
//      */
//     private Map<String, Long> groupTachesByChapitre(List<Taches> taches) {
//         return taches.stream()
//             .filter(tache -> tache.getChapitre() != null && tache.getChapitre().getName() != null)
//             .collect(Collectors.groupingBy(
//                 tache -> tache.getChapitre().getName(),
//                 Collectors.counting()
//             ));
//     }
    
//     /**
//      * Groupe les tâches par sous-module
//      */
//     private Map<String, Long> groupTachesBySousModule(List<Taches> taches) {
//         return taches.stream()
//             .filter(tache -> tache.getChapitre() != null 
//                 && tache.getChapitre().getSousModules() != null
//                 && tache.getChapitre().getSousModules().getName() != null)
//             .collect(Collectors.groupingBy(
//                 tache -> tache.getChapitre().getSousModules().getName(),
//                 Collectors.counting()
//             ));
//     }
    
//     /**
//      * Calcule le nombre de jours ouvrables entre deux dates
//      */
//     private long calculateJoursOuvrables(LocalDateTime start, LocalDateTime end) {
//         return start.toLocalDate().datesUntil(end.toLocalDate().plusDays(1))
//             .filter(date -> date.getDayOfWeek() != DayOfWeek.SATURDAY 
//                 && date.getDayOfWeek() != DayOfWeek.SUNDAY)
//             .count();
//     }
    
//     /**
//      * Calcule le taux de completion en pourcentage
//      */
//     private double calculateTauxCompletion(int totalTaches, int tachesCompletees) {
//         if (totalTaches == 0) return 0.0;
//         return Math.round((double) tachesCompletees / totalTaches * 10000.0) / 100.0;
//     }
    
//     /**
//      * Calcule l'avancement par module pour un projet
//      */
//     private Map<String, Double> calculateAvancementParModule(String projetId) {
//         Map<String, Double> avancement = new HashMap<>();
        
//         try {
//             List<Modules> modules = moduleRepository.findByProjetProjectID(projetId);
            
//             for (Modules module : modules) {
//                 List<Taches> tachesModule = tacheRepository.findByModuleId(module.getId());
//                 int tachesCompletees = (int) tachesModule.stream()
//                     .filter(tache -> Boolean.TRUE.equals(tache.getCompleted()))
//                     .count();
                
//                 double tauxCompletion = calculateTauxCompletion(tachesModule.size(), tachesCompletees);
//                 avancement.put(module.getName(), tauxCompletion);
//             }
//         } catch (Exception e) {
//             log.error("Erreur lors du calcul de l'avancement par module pour le projet {}: {}", projetId, e.getMessage());
//         }
        
//         return avancement;
//     }
    
//     /**
//      * Calcule l'avancement par sous-module pour un projet
//      */
//     private Map<String, Double> calculateAvancementParSousModule(String projetId) {
//         Map<String, Double> avancement = new HashMap<>();
        
//         try {
//             List<SousModules> sousModules = sousModuleRepository.findByProjetId(projetId);
            
//             for (SousModules sousModule : sousModules) {
//                 List<Taches> tachesSousModule = tacheRepository.findBySousModuleId(sousModule.getId());
//                 int tachesCompletees = (int) tachesSousModule.stream()
//                     .filter(tache -> Boolean.TRUE.equals(tache.getCompleted()))
//                     .count();
                
//                 double tauxCompletion = calculateTauxCompletion(tachesSousModule.size(), tachesCompletees);
//                 avancement.put(sousModule.getName(), tauxCompletion);
//             }
//         } catch (Exception e) {
//             log.error("Erreur lors du calcul de l'avancement par sous-module pour le projet {}: {}", projetId, e.getMessage());
//         }
        
//         return avancement;
//     }
    
//     /**
//      * Récupère les dernières tâches complétées d'un projet
//      */
//     private List<Taches> getDernieresTachesCompletees(String projetId, int limit) {
//         try {
//             return tacheRepository.findRecentCompletedByProjetId(projetId, limit);
//         } catch (Exception e) {
//             log.error("Erreur lors de la récupération des dernières tâches du projet {}: {}", projetId, e.getMessage());
//             return new ArrayList<>();
//         }
//     }
    
//     /**
//      * Calcule les tâches par sous-module pour un module donné
//      */
//     private Map<String, Integer> calculateTachesParSousModuleInModule(String moduleId) {
//         Map<String, Integer> tachesParSousModule = new HashMap<>();
        
//         try {
//             List<SousModules> sousModules = sousModuleRepository.findByModule(moduleId);
            
//             for (SousModules sousModule : sousModules) {
//                 List<Taches> taches = tacheRepository.findBySousModuleId(sousModule.getId());
//                 int tachesCompletees = (int) taches.stream()
//                     .filter(tache -> Boolean.TRUE.equals(tache.getCompleted()))
//                     .count();
                
//                 tachesParSousModule.put(sousModule.getName(), tachesCompletees);
//             }
//         } catch (Exception e) {
//             log.error("Erreur lors du calcul des tâches par sous-module pour le module {}: {}", moduleId, e.getMessage());
//         }
        
//         return tachesParSousModule;
//     }
    
//     /**
//      * Retourne les bornes de la semaine courante (lundi à dimanche)
//      */
//     private LocalDateTime[] getCurrentWeekBounds() {
//         LocalDateTime startOfWeek = LocalDateTime.now()
//             .with(DayOfWeek.MONDAY)
//             .withHour(0).withMinute(0).withSecond(0).withNano(0);
//         LocalDateTime endOfWeek = startOfWeek.plusDays(6)
//             .withHour(23).withMinute(59).withSecond(59).withNano(999999999);
        
//         return new LocalDateTime[]{startOfWeek, endOfWeek};
//     }
    
//     /**
//      * Retourne les bornes du mois courant
//      */
//     private LocalDateTime[] getCurrentMonthBounds() {
//         LocalDateTime startOfMonth = LocalDateTime.now()
//             .withDayOfMonth(1)
//             .withHour(0).withMinute(0).withSecond(0).withNano(0);
//         LocalDateTime endOfMonth = startOfMonth.plusMonths(1).minusNanos(1);
        
//         return new LocalDateTime[]{startOfMonth, endOfMonth};
//     }
    
//     /**
//      * Compare les performances avec la semaine précédente
//      */
//     private WeeklyComparison compareWithPreviousWeek(String userId) {
//         try {
//             LocalDateTime[] currentWeekBounds = getCurrentWeekBounds();
//             LocalDateTime startOfLastWeek = currentWeekBounds[0].minusWeeks(1);
//             LocalDateTime endOfLastWeek = currentWeekBounds[1].minusWeeks(1);
            
//             List<Taches> tachesSemainePrecedente = tacheRepository.findByUserIdAndDateValidationBetween(
//                 userId, startOfLastWeek, endOfLastWeek);
            
//             List<Taches> tachesSemaineCourante = tacheRepository.findByUserIdAndDateValidationBetween(
//                 userId, currentWeekBounds[0], currentWeekBounds[1]);
            
//             int semainePrecedente = tachesSemainePrecedente.size();
//             int semaineCourante = tachesSemaineCourante.size();
//             int variation = semaineCourante - semainePrecedente;
            
//             double pourcentageVariation = semainePrecedente > 0 
//                 ? Math.round((double) variation / semainePrecedente * 10000.0) / 100.0
//                 : (semaineCourante > 0 ? 100.0 : 0.0);
            
//             return new WeeklyComparison(semainePrecedente, variation, pourcentageVariation);
            
//         } catch (Exception e) {
//             log.error("Erreur lors de la comparaison hebdomadaire pour {}: {}", userId, e.getMessage());
//             return new WeeklyComparison(0, 0, 0.0);
//         }
//     }
    
//     /**
//      * Calcule les tendances hebdomadaires sur plusieurs semaines
//      */
//     private List<WeeklyTrend> calculateWeeklyTrends(String userId, int numberOfWeeks) {
//         List<WeeklyTrend> trends = new ArrayList<>();
        
//         for (int i = 0; i < numberOfWeeks; i++) {
//             LocalDateTime weekStart = LocalDateTime.now()
//                 .minusWeeks(i)
//                 .with(DayOfWeek.MONDAY)
//                 .withHour(0).withMinute(0).withSecond(0).withNano(0);
//             LocalDateTime weekEnd = weekStart.plusDays(6)
//                 .withHour(23).withMinute(59).withSecond(59).withNano(999999999);
            
//             List<Taches> weeklyTaches = tacheRepository.findByUserIdAndDateValidationBetween(
//                 userId, weekStart, weekEnd);
            
//             trends.add(new WeeklyTrend(weekStart, weeklyTaches.size()));
//         }
        
//         return trends;
//     }
    
//     /**
//      * Calcule la moyenne mensuelle à partir des tendances hebdomadaires
//      */
//     private double calculateMoyenneMensuelle(List<WeeklyTrend> trends) {
//         if (trends.isEmpty()) return 0.0;
        
//         double totalTaches = trends.stream()
//             .mapToInt(WeeklyTrend::nombreTaches)
//             .sum();
        
//         // Estimation mensuelle basée sur 4.33 semaines par mois
//         return Math.round(totalTaches / trends.size() * 433.0) / 100.0;
//     }
    
//     /**
//      * Analyse la tendance générale des performances
//      */
//     private String analyzeGeneralTrend(List<WeeklyTrend> trends) {
//         if (trends.size() < 3) return "INSUFFISANT_DE_DONNEES";
        
//         // Tri par date (plus récent en premier)
//         List<WeeklyTrend> sortedTrends = new ArrayList<>(trends);
//         sortedTrends.sort((t1, t2) -> t2.semaineDebut().compareTo(t1.semaineDebut()));
        
//         // Calcul des moyennes sur les premières et dernières semaines
//         int n = Math.min(3, sortedTrends.size() / 2);
//         double moyenneRecente = sortedTrends.subList(0, n).stream()
//             .mapToInt(WeeklyTrend::nombreTaches)
//             .average()
//             .orElse(0.0);
        
//         double moyenneAncienne = sortedTrends.subList(sortedTrends.size() - n, sortedTrends.size()).stream()
//             .mapToInt(WeeklyTrend::nombreTaches)
//             .average()
//             .orElse(0.0);
        
//         double variation = ((moyenneRecente - moyenneAncienne) / Math.max(moyenneAncienne, 1)) * 100;
        
//         if (variation > 15.0) return "AMÉLIORATION";
//         if (variation < -15.0) return "DÉCLIN";
//         return "STABLE";
//     }
    
//     /**
//      * Calcule les objectifs et réalisations
//      */
//     private Map<String, Object> calculateObjectifsRealisations(String userId) {
//         Map<String, Object> objectifs = new HashMap<>();
        
//         try {
//             LocalDateTime[] monthBounds = getCurrentMonthBounds();
//             List<Taches> tachesMois = tacheRepository.findByUserIdAndDateValidationBetween(
//                 userId, monthBounds[0], monthBounds[1]);
            
//             LocalDateTime[] weekBounds = getCurrentWeekBounds();
//             List<Taches> tachesSemaine = tacheRepository.findByUserIdAndDateValidationBetween(
//                 userId, weekBounds[0], weekBounds[1]);
            
//             objectifs.put("objectifHebdomadaire", OBJECTIF_HEBDOMADAIRE_DEFAULT);
//             objectifs.put("objectifMensuel", OBJECTIF_MENSUEL_DEFAULT);
//             objectifs.put("realisationHebdomadaire", tachesSemaine.size());
//             objectifs.put("realisationMensuelle", tachesMois.size());
            
//             double pourcentageHebdo = (double) tachesSemaine.size() / OBJECTIF_HEBDOMADAIRE_DEFAULT * 100.0;
//             double pourcentageMensuel = (double) tachesMois.size() / OBJECTIF_MENSUEL_DEFAULT * 100.0;
            
//             objectifs.put("pourcentageHebdomadaire", Math.min(Math.round(pourcentageHebdo * 100.0) / 100.0, 100.0));
//             objectifs.put("pourcentageMensuel", Math.min(Math.round(pourcentageMensuel * 100.0) / 100.0, 100.0));
            
//         } catch (Exception e) {
//             log.error("Erreur lors du calcul des objectifs pour {}: {}", userId, e.getMessage());
//             objectifs.put("error", "Erreur lors du calcul des objectifs");
//         }
        
//         return objectifs;
//     }
    
//     /**
//      * Analyse de la productivité par jour de la semaine
//      */
//     private Map<DayOfWeek, Long> getProductiviteParJourSemaine(String userId) {
//         try {
//             List<Taches> allUserTaches = tacheRepository.findByUserId(userId);
            
//             return allUserTaches.stream()
//                 .filter(tache -> tache.getDateValidation() != null)
//                 .collect(Collectors.groupingBy(
//                     tache -> tache.getDateValidation().getDayOfWeek(),
//                     Collectors.counting()
//                 ));
//         } catch (Exception e) {
//             log.error("Erreur lors du calcul de la productivité par jour pour {}: {}", userId, e.getMessage());
//             return new HashMap<>();
//         }
//     }
    
//     /**
//      * Performance par moment de la journée
//      */
//     private Map<String, Long> getPerformanceParMomentJournee(String userId) {
//         try {
//             List<Taches> allUserTaches = tacheRepository.findByUserId(userId);
            
//             return allUserTaches.stream()
//                 .filter(tache -> tache.getDateValidation() != null)
//                 .collect(Collectors.groupingBy(
//                     tache -> categorizeTimeOfDay(tache.getDateValidation().getHour()),
//                     Collectors.counting()
//                 ));
//         } catch (Exception e) {
//             log.error("Erreur lors du calcul de la performance par moment pour {}: {}", userId, e.getMessage());
//             return new HashMap<>();
//         }
//     }
    
//     /**
//      * Catégorise l'heure de la journée
//      */
//     private String categorizeTimeOfDay(int hour) {
//         if (hour >= 6 && hour < 12) return "Matin";
//         else if (hour >= 12 && hour < 18) return "Après-midi";
//         else if (hour >= 18 && hour < 22) return "Soirée";
//         else return "Nuit";
//     }
    
//     // ===================== MÉTHODES DE CRÉATION D'OBJETS VIDES =====================
    
//     private UserPerformanceStats createEmptyUserPerformanceStats(String userId, LocalDateTime start, LocalDateTime end) {
//         return UserPerformanceStats.builder()
//             .userId(userId)
//             .totalTachesCompletees(0)
//             .moyenneQuotidienne(0.0)
//             .tachesParJour(new HashMap<>())
//             .tachesParChapitre(new HashMap<>())
//             .tachesParSousModule(new HashMap<>())
//             .periodeDebut(start)
//             .periodeFin(end)
//             .build();
//     }
    
//     private ProjectPerformanceStats createEmptyProjectPerformanceStats(String projetId) {
//         return ProjectPerformanceStats.builder()
//             .projetId(projetId)
//             .totalTaches(0)
//             .tachesCompletees(0)
//             .tauxCompletion(0.0)
//             .avancementParModule(new HashMap<>())
//             .avancementParSousModule(new HashMap<>())
//             .dernieresTachesCompletees(new ArrayList<>())
//             .build();
//     }
    
//     private ModulePerformanceStats createEmptyModulePerformanceStats(String moduleId) {
//         return ModulePerformanceStats.builder()
//             .moduleId(moduleId)
//             .totalTaches(0)
//             .tachesCompletees(0)
//             .tauxCompletion(0.0)
//             .tachesParSousModule(new HashMap<>())
//             .build();
//     }
    
//     private WeeklyStats createEmptyWeeklyStats(String userId) {
//         return WeeklyStats.builder()
//             .userId(userId)
//             .tachesCetteSemaine(0)
//             .tachesParJour(new HashMap<>())
//             .objectifAtteint(false)
//             .comparaisonSemainePrecedente(new WeeklyComparison(0, 0, 0.0))
//             .build();
//     }
    
//     private PerformanceTrends createEmptyPerformanceTrends(String userId) {
//         return PerformanceTrends.builder()
//             .userId(userId)
//             .tendancesHebdomadaires(new ArrayList<>())
//             .moyenneMensuelle(0.0)
//             .tendanceGenerale("AUCUNE_DONNEE")
//             .build();
//     }
// }