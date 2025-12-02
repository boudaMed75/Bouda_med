package bouda.med.company.dao;

import bouda.med.company.models.Projet;
import bouda.med.company.user.User;
import io.lettuce.core.dynamic.annotation.Param;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface ProjetDao extends JpaRepository<Projet, String> {
    List<Projet> findByChefId(String userId);
    List<Projet> findByIsActive(boolean isActive);


    @Query("SELECT p FROM Projet p WHERE p.start_date <= :currentDate AND p.end_date >= :currentDate")
    List<Projet> findActiveProjects(Date currentDate);




     List<Projet> findByChef(User chef);
    
    /**
     * Find projects by project manager ID
     */
    // @Query("SELECT p FROM Projet p WHERE p.chef.id = :chefId")
    // List<Projet> findByChefId(@Param("chefId") String chefId);
    
    /**
     * Find active projects
     */
    List<Projet> findByIsActiveTrue();
    
    /**
     * Find projects by name containing (case insensitive)
     */
    @Query("SELECT p FROM Projet p WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Projet> findByNameContainingIgnoreCase(@Param("name") String name);
    
    /**
     * Find projects within date range
     */
    @Query("SELECT p FROM Projet p WHERE p.start_date >= :startDate AND p.end_date <= :endDate")
    List<Projet> findByDateRange(@Param("startDate") Date startDate, @Param("endDate") Date endDate);
    
    /**
     * Find current active projects (ongoing)
     */
    @Query("SELECT p FROM Projet p WHERE p.isActive = true AND p.start_date <= CURRENT_DATE AND p.end_date >= CURRENT_DATE")
    List<Projet> findCurrentActiveProjects();
    
    /**
     * Find projects supervised by user (through modules)
     */
    @Query("SELECT DISTINCT p FROM Projet p JOIN p.modules m WHERE m.encadrant.id = :userId")
    List<Projet> findProjectsSupervisedByUser(@Param("userId") String userId);
    
    /**
     * Find projects with launch meetings
     */
    @Query("SELECT p FROM Projet p WHERE p.reunionLancement IS NOT NULL")
    List<Projet> findProjectsWithLaunchMeetings();
    
    /**
     * Find projects without assigned project manager
     */
    @Query("SELECT p FROM Projet p WHERE p.chef IS NULL")
    List<Projet> findProjectsWithoutManager();
    
    /**
     * Count projects by manager
     */
    @Query("SELECT COUNT(p) FROM Projet p WHERE p.chef.id = :chefId")
    Long countByChefId(@Param("chefId") String chefId);
    
    /**
     * Find projects ending soon (within specified days)
     */
    @Query("SELECT p FROM Projet p WHERE p.isActive = true AND p.end_date BETWEEN CURRENT_DATE AND :endDate")
    List<Projet> findProjectsEndingSoon(@Param("endDate") Date endDate);
    
    /**
     * Find projects with grade above threshold
     */
    @Query("SELECT p FROM Projet p WHERE p.note >= :minNote")
    List<Projet> findByNoteGreaterThanEqual(@Param("minNote") Double minNote);
    
    /**
     * Find projects by status and manager
     */
    List<Projet> findByIsActiveAndChef(Boolean isActive, User chef);
    
    /**
     * Get project statistics
     */
    @Query("SELECT " +
           "COUNT(p) as totalProjects, " +
           "COUNT(CASE WHEN p.isActive = true THEN 1 END) as activeProjects, " +
           "COUNT(CASE WHEN p.chef IS NULL THEN 1 END) as projectsWithoutManager " +
           "FROM Projet p")
    Object getProjectStatistics();



    //List<Projet> findByStartDateBeforeAndEndDateAfter(Date startDateBefore, Date endDateAfter);
}
