// package bouda.med.company.DTO.perfermance;


// @Data
// @Builder
// public class UserPerformanceStats {
//     private String userId;
//     private int totalTachesCompletees;
//     private double moyenneQuotidienne;
//     private Map<LocalDate, Long> tachesParJour;
//     private Map<String, Long> tachesParChapitre;
//     private Map<String, Long> tachesParSousModule;
//     private LocalDateTime periodeDebut;
//     private LocalDateTime periodeFin;
// }

// @Data
// @Builder
// public class ProjectPerformanceStats {
//     private String projetId;
//     private int totalTaches;
//     private int tachesCompletees;
//     private double tauxCompletion;
//     private Map<String, Double> avancementParModule;
//     private Map<String, Double> avancementParSousModule;
//     private List<Taches> dernieresTachesCompletees;
// }

// @Data
// @Builder
// public class ModulePerformanceStats {
//     private String moduleId;
//     private int totalTaches;
//     private int tachesCompletees;
//     private double tauxCompletion;
//     private Map<String, Integer> tachesParSousModule;
// }

// @Data
// @Builder
// public class WeeklyStats {
//     private String userId;
//     private int tachesCetteSemaine;
//     private Map<LocalDate, Long> tachesParJour;
//     private boolean objectifAtteint;
//     private WeeklyComparison comparaisonSemainePrecedente;
// }

// @Data
// @Builder
// public class PerformanceTrends {
//     private String userId;
//     private List<WeeklyTrend> tendancesHebdomadaires;
//     private double moyenneMensuelle;
//     private String tendanceGenerale; // "AMÉLIORATION", "STABLE", "DÉCLIN"
// }

// public record WeeklyTrend(LocalDateTime semaineDebut, int nombreTaches) {}
// public record WeeklyComparison(int semainePrecedente, int variation, double pourcentageVariation) {}