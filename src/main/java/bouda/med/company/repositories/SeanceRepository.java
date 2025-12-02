package bouda.med.company.repositories;

import java.time.LocalTime;
import java.util.Date;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import bouda.med.company.models.Seance;

@Repository
public interface SeanceRepository extends JpaRepository<Seance, String> {
    
    /**
     * Trouve toutes les séances d'un emploi du temps triées par jour et heure
     */
    List<Seance> findByEmploiDuTempsIdOrderByJourSemaineAscHeureDebutAsc(String emploiDuTempsId);
    
    /**
     * Trouve les séances d'un jour spécifique triées par heure
     */
    List<Seance> findByEmploiDuTempsIdAndJourSemaineOrderByHeureDebutAsc(
            String emploiDuTempsId, Seance.JourSemaine jourSemaine);
    
    /**
     * Trouve les séances d'un module spécifique
     */
    List<Seance> findByModuleIdOrderByJourSemaineAscHeureDebutAsc(String moduleId);
    
    /**
     * Trouve les séances par statut
     */
    List<Seance> findByStatusSeanceOrderByJourSemaineAscHeureDebutAsc(Seance.StatusSeance status);
    
    /**
     * Trouve les séances d'une date spécifique
     */
    List<Seance> findByDateSeanceOrderByHeureDebutAsc(Date dateSeance);
    
    /**
     * Trouve les séances dans une plage horaire
     */
    @Query("SELECT s FROM Seance s WHERE s.emploiDuTemps.id = :emploiDuTempsId " +
           "AND s.heureDebut >= :heureDebut AND s.heureFin <= :heureFin " +
           "ORDER BY s.jourSemaine ASC, s.heureDebut ASC")
    List<Seance> findSeancesInTimeRange(@Param("emploiDuTempsId") String emploiDuTempsId,
                                       @Param("heureDebut") LocalTime heureDebut,
                                       @Param("heureFin") LocalTime heureFin);
    
    /**
     * Trouve les séances sans module assigné
     */
    @Query("SELECT s FROM Seance s WHERE s.emploiDuTemps.id = :emploiDuTempsId AND s.module IS NULL " +
           "ORDER BY s.jourSemaine ASC, s.heureDebut ASC")
    List<Seance> findSeancesSansModule(@Param("emploiDuTempsId") String emploiDuTempsId);
    
    /**
     * Trouve les séances en cours
     */
    @Query("SELECT s FROM Seance s WHERE s.statusSeance = 'EN_COURS' " +
           "ORDER BY s.heureDebut ASC")
    List<Seance> findSeancesEnCours();
    
    /**
     * Compte les séances par statut pour un emploi du temps
     */
    @Query("SELECT COUNT(s) FROM Seance s WHERE s.emploiDuTemps.id = :emploiDuTempsId " +
           "AND s.statusSeance = :status")
    long countByEmploiDuTempsIdAndStatus(@Param("emploiDuTempsId") String emploiDuTempsId,
                                        @Param("status") Seance.StatusSeance status);
    
    /**
     * Supprime toutes les séances d'un emploi du temps
     */
    @Modifying
    @Query("DELETE FROM Seance s WHERE s.emploiDuTemps.id = :emploiDuTempsId")
    void deleteByEmploiDuTempsId(@Param("emploiDuTempsId") String emploiDuTempsId);
    
    /**
     * Met à jour le statut de toutes les séances d'un emploi du temps
     */
    @Modifying
    @Query("UPDATE Seance s SET s.statusSeance = :nouveauStatus " +
           "WHERE s.emploiDuTemps.id = :emploiDuTempsId")
    int updateStatusForAllSeances(@Param("emploiDuTempsId") String emploiDuTempsId,
                                 @Param("nouveauStatus") Seance.StatusSeance nouveauStatus);
    
    /**
     * Trouve les séances qui se chevauchent (même jour et heures qui se croisent)
     */
    @Query("SELECT s FROM Seance s WHERE s.emploiDuTemps.id = :emploiDuTempsId " +
           "AND s.jourSemaine = :jour " +
           "AND ((s.heureDebut < :heureFin AND s.heureFin > :heureDebut))")
    List<Seance> findSeancesEnConflit(@Param("emploiDuTempsId") String emploiDuTempsId,
                                     @Param("jour") Seance.JourSemaine jour,
                                     @Param("heureDebut") LocalTime heureDebut,
                                     @Param("heureFin") LocalTime heureFin);
    
    /**
     * Trouve les prochaines séances à venir
     */
    @Query("SELECT s FROM Seance s WHERE s.dateSeance >= CURRENT_DATE " +
           "AND s.statusSeance = 'PLANIFIEE' " +
           "ORDER BY s.dateSeance ASC, s.heureDebut ASC")
    List<Seance> findProchainesSeances();
    
    /**
     * Trouve toutes les séances des modules d'un encadrant
     */
    @Query("SELECT s FROM Seance s WHERE s.module.encadrant.id = :encadrantId " +
           "ORDER BY s.jourSemaine ASC, s.heureDebut ASC")
    List<Seance> findByEncadrantId(@Param("encadrantId") String encadrantId);
    
    /**
     * Trouve les séances des modules d'un encadrant dans les projets actifs
     */
    @Query("SELECT s FROM Seance s WHERE s.module.encadrant.id = :encadrantId " +
           "AND s.module.projet.isActive = true " +
           "ORDER BY s.jourSemaine ASC, s.heureDebut ASC")
    List<Seance> findByEncadrantIdAndActiveProjects(@Param("encadrantId") String encadrantId);
    
    /**
     * Trouve les séances d'un projet spécifique pour un encadrant
     */
    @Query("SELECT s FROM Seance s WHERE s.module.encadrant.id = :encadrantId " +
           "AND s.module.projet.projectID = :projectId " +
           "ORDER BY s.jourSemaine ASC, s.heureDebut ASC")
    List<Seance> findByEncadrantIdAndProjectId(@Param("encadrantId") String encadrantId, 
                                               @Param("projectId") String projectId);
    
    /**
     * Trouve les séances d'un module spécifique pour un encadrant
     */
    @Query("SELECT s FROM Seance s WHERE s.module.encadrant.id = :encadrantId " +
           "AND s.module.id = :moduleId " +
           "ORDER BY s.jourSemaine ASC, s.heureDebut ASC")
    List<Seance> findByEncadrantIdAndModuleId(@Param("encadrantId") String encadrantId, 
                                              @Param("moduleId") String moduleId);
    
    /**
     * Trouve les séances actives d'un encadrant (emploi du temps actif et projet actif)
     */
    @Query("SELECT s FROM Seance s WHERE s.module.encadrant.id = :encadrantId " +
           "AND s.module.projet.isActive = true " +
           "AND s.emploiDuTemps.estActif = true " +
           "AND s.statusSeance != 'ANNULEE' " +
           "ORDER BY s.jourSemaine ASC, s.heureDebut ASC")
    List<Seance> findActiveSeancesByEncadrantId(@Param("encadrantId") String encadrantId);
}