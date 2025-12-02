package bouda.med.company.dao;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import bouda.med.company.models.Projet;
import bouda.med.company.models.Renion;

@Repository
public interface RenionDao extends JpaRepository<Renion,String>{

    Optional<Renion> findTopByOrderByIdDesc();

    List<Renion> findByProjetRenion(Projet projetRenion);

    List<Renion> findByProjetRenionProjectID(String projectID);
    
    // Méthodes pour la génération automatique de réunions
    void deleteByProjetRenionAndType(Projet projetRenion, Renion.TypeReunion type);
    
    List<Renion> findByProjetRenionAndType(Projet projetRenion, Renion.TypeReunion type);
    
    // Méthodes pour les notifications de réunions du weekend
    List<Renion> findByProjetRenionAndDate(Projet projetRenion, Date date);
    
    @Query("SELECT r FROM Renion r WHERE r.projetRenion = :projet AND DATE(r.date) = DATE(:date)")
    List<Renion> findByProjetRenionAndDateOnly(@Param("projet") Projet projetRenion, @Param("date") Date date);
    
    @Query("SELECT r FROM Renion r WHERE DATE(r.date) = DATE(:date) AND r.statut != 'ANNULEE'")
    List<Renion> findAllByDateAndNotCancelled(@Param("date") Date date);
    
    @Query("SELECT r FROM Renion r WHERE r.projetRenion.projectID IN :projectIds AND DATE(r.date) = DATE(:date) AND r.statut != 'ANNULEE'")
    List<Renion> findByProjectIdsAndDateAndNotCancelled(@Param("projectIds") List<String> projectIds, @Param("date") Date date);
    
    // Méthode pour trouver les réunions à venir pour un utilisateur
    @Query("SELECT DISTINCT r FROM Renion r , Participant p " +
           "WHERE (r.projetRenion.chef.id = :userId " +
           "   OR r.projetRenion.projectID IN (" +
           "       SELECT m.projet.projectID FROM Modules m WHERE m.encadrant.id = :userId" +
           "   ) )" +
           "AND r.date BETWEEN :startDate AND :endDate " +
           "AND r.statut != 'ANNULEE' " +
           "ORDER BY r.date ASC")
    List<Renion> findUpcomingMeetingsForUser(@Param("userId") String userId, 
                                            @Param("startDate") Date startDate, 
                                            @Param("endDate") Date endDate);
    
    // Méthode pour trouver les réunions par type et plage de dates
    @Query("SELECT r FROM Renion r WHERE r.type = :type " +
           "AND r.date BETWEEN :startDate AND :endDate " +
           "AND r.statut != 'ANNULEE' " +
           "ORDER BY r.date ASC")
    List<Renion> findByTypeAndDateBetween(@Param("type") Renion.TypeReunion type,
                                         @Param("startDate") Date startDate,
                                         @Param("endDate") Date endDate);
    
    
}
