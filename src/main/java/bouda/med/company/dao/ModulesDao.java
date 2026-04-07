package bouda.med.company.dao;

import bouda.med.company.models.Modules;
import bouda.med.company.models.Projet;
import io.lettuce.core.dynamic.annotation.Param;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.Optional;

@Repository
public interface ModulesDao extends JpaRepository<Modules, String> {
    List<Modules> findByProjetProjectID(String projectId);
    List<Modules> findByEncadrantId(String userId);
    Optional<Modules> findByIdAndEncadrantId(String moduleId, String encadrantId);
    List<Modules> findByEncadrantIdAndProjetProjectID(String encadrantId, String projetId);

    /** Récupère les sous-modules d'un module parent (relation réflexive) */
    List<Modules> findByParentModuleId(String parentModuleId);

    /** Récupère tous les modules racines (sans parent) */
    List<Modules> findByParentModuleIsNull();


    // boolean existsByProjetProjectIDAndEncadrantId(String projectId, String encadrantId);
    
    // // Vérifie si un encadrant existe pour un module spécifique
    // boolean existsByIdAndEncadrantId(String moduleId, String encadrantId);
    
    // // Récupère tous les modules d'un projet où l'utilisateur est encadrant
    // List<Modules> findByProjetProjectIDAndEncadrantId(String projectId, String encadrantId);
    
    // // Récupère un module avec son projet et encadrant (pour les jointures)
    // @Query("SELECT m FROM Modules m JOIN FETCH m.projet JOIN FETCH m.encadrant WHERE m.id = :moduleId")
    // Optional<Modules> findByIdWithProjectAndEncadrant(@Param("moduleId") String moduleId);
    
    /**
     * Delete all modules by project ID
     */
    @Modifying
    @Transactional
    @Query("DELETE FROM Modules m WHERE m.projet.projectID = :projectId")
    void deleteByProjetProjectID(@Param("projectId") String projectId);
    
    // Vérifie si un encadrant existe pour un projet actif (basé sur les dates)
    @Query("SELECT CASE WHEN COUNT(m) > 0 THEN true ELSE false END " +
           "FROM Modules m WHERE m.projet.projectID = :projectId " +
           "AND m.encadrant.id = :encadrantId " +
           "AND CURRENT_DATE BETWEEN m.projet.start_date AND m.projet.end_date")
    boolean existsByProjetProjectIDAndEncadrantId(@Param("projectId") String projectId, 
                                                 @Param("encadrantId") String encadrantId);
    
    // Vérifie si un encadrant existe pour un module actif (basé sur les dates)
    @Query("SELECT CASE WHEN COUNT(m) > 0 THEN true ELSE false END " +
           "FROM Modules m WHERE m.id = :moduleId " +
           "AND m.encadrant.id = :encadrantId " +
           "AND CURRENT_DATE BETWEEN m.start_date AND m.end_date")
    boolean existsByIdAndEncadrantId(@Param("moduleId") String moduleId, 
                                    @Param("encadrantId") String encadrantId);
    
    // Récupère tous les modules actifs d'un projet où l'utilisateur est encadrant (basé sur les dates)
    @Query("SELECT m FROM Modules m WHERE m.projet.projectID = :projectId " +
           "AND m.encadrant.id = :encadrantId " +
           "AND CURRENT_DATE BETWEEN m.start_date AND m.end_date " +
           "AND CURRENT_DATE BETWEEN m.projet.start_date AND m.projet.end_date")
    List<Modules> findByProjetProjectIDAndEncadrantId(@Param("projectId") String projectId, 
                                                     @Param("encadrantId") String encadrantId);
    
    // Récupère un module actif avec son projet et encadrant (pour les jointures)
    @Query("SELECT m FROM Modules m JOIN FETCH m.projet JOIN FETCH m.encadrant " +
           "WHERE m.id = :moduleId " +
           "AND CURRENT_DATE BETWEEN m.start_date AND m.end_date " +
           "AND CURRENT_DATE BETWEEN m.projet.start_date AND m.projet.end_date")
    Optional<Modules> findByIdWithProjectAndEncadrant(@Param("moduleId") String moduleId);
    
    // Trouver tous les projets actifs où l'utilisateur est encadrant (basé sur les dates)
    @Query("SELECT DISTINCT m.projet FROM Modules m " +
           "WHERE m.encadrant.id = :encadrantId " +
           "AND CURRENT_DATE BETWEEN m.projet.start_date AND m.projet.end_date " )
    List<Projet> findActiveProjectsByEncadrantId(@Param("encadrantId") String encadrantId);

    @Query("SELECT DISTINCT m.projet FROM Modules m " +
           "WHERE m.encadrant.id = :encadrantId " +
           "AND CURRENT_DATE NOT BETWEEN m.projet.start_date AND m.projet.end_date " 
           )
    List<Projet> findNotActiveProjectsByEncadrantId(@Param("encadrantId") String encadrantId);
    
    
    // Compter le nombre de projets actifs par encadrant (basé sur les dates)
    @Query("SELECT COUNT(DISTINCT m.projet) FROM Modules m " +
           "WHERE m.encadrant.id = :encadrantId " +
           "AND m.projet.isActive = true " +
           "AND CURRENT_DATE BETWEEN m.projet.start_date AND m.projet.end_date " +
           "AND CURRENT_DATE BETWEEN m.start_date AND m.end_date")
    Long countActiveProjectsByEncadrantId(@Param("encadrantId") String encadrantId);
    
    // Récupère tous les modules actifs de l'encadrant (basé sur les dates)
    @Query("SELECT m FROM Modules m JOIN FETCH m.projet " +
           "WHERE m.encadrant.id = :encadrantId " +
           "AND CURRENT_DATE BETWEEN m.start_date AND m.end_date " +
           "AND m.projet.isActive = true " +
           "AND CURRENT_DATE BETWEEN m.projet.start_date AND m.projet.end_date")
    List<Modules> findActiveModulesByEncadrantId(@Param("encadrantId") String encadrantId);
    
    // Vérifie si un module est actif pour un encadrant (basé sur les dates)
    @Query("SELECT CASE WHEN COUNT(m) > 0 THEN true ELSE false END " +
           "FROM Modules m WHERE m.id = :moduleId " +
           "AND m.encadrant.id = :encadrantId " +
           "AND CURRENT_DATE BETWEEN m.start_date AND m.end_date " +
           "AND m.projet.isActive = true " +
           "AND CURRENT_DATE BETWEEN m.projet.start_date AND m.projet.end_date")
    boolean isModuleActiveForEncadrant(@Param("moduleId") String moduleId, 
                                      @Param("encadrantId") String encadrantId);

}