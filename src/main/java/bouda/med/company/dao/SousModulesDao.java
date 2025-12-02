package bouda.med.company.dao;

import bouda.med.company.models.Modules;
import bouda.med.company.models.SousModules;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface SousModulesDao extends JpaRepository<SousModules, String> {
    
    /**
     * Find sub-modules by parent module
     * 
     */


     List<SousModules> findByModuleId(String moduleId);
    List<SousModules> findByActive(Boolean active);
    List<SousModules> findByModule(Modules module);
    
    
    /**
     * Find active sub-modules
     */
    List<SousModules> findByActiveTrue();
    
    /**
     * Find sub-modules by project ID (through module relationship)
     */
    @Query("SELECT sm FROM SousModules sm WHERE sm.module.projet.projectID = :projectId")
    List<SousModules> findByProjectId(@Param("projectId") String projectId);
    
    /**
     * Find sub-modules by supervisor ID (through module relationship)
     */
    @Query("SELECT sm FROM SousModules sm WHERE sm.module.encadrant.id = :encadrantId")
    List<SousModules> findByEncadrantId(@Param("encadrantId") String encadrantId);
    
    /**
     * Count sub-modules by module
     */
    @Query("SELECT COUNT(sm) FROM SousModules sm WHERE sm.module.id = :moduleId")
    Long countByModuleId(@Param("moduleId") String moduleId);
    
    /**
     * Find sub-modules by name containing (case insensitive)
     */
    @Query("SELECT sm FROM SousModules sm WHERE LOWER(sm.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<SousModules> findByNameContainingIgnoreCase(@Param("name") String name);
    
    /**
     * Find sub-modules with grade above threshold
     */
    @Query("SELECT sm FROM SousModules sm WHERE sm.note_sous_module >= :minNote")
    List<SousModules> findByNoteGreaterThanEqual(@Param("minNote") Double minNote);
    
    /**
     * Find sub-modules by module and active status
     */
    List<SousModules> findByModuleAndActive(Modules module, Boolean active);
    
    /**
     * Find all sub-modules for a specific project with their module information
     */
    @Query("SELECT sm FROM SousModules sm JOIN FETCH sm.module m WHERE m.projet.projectID = :projectId")
    List<SousModules> findByProjectIdWithModule(@Param("projectId") String projectId);
    
    /**
     * Delete all sub-modules by module ID
     */
    @Modifying
    @Transactional
    @Query("DELETE FROM SousModules sm WHERE sm.module.id = :moduleId")
    void deleteByModuleId(@Param("moduleId") String moduleId);
    
    /**
     * Delete all sub-modules by project ID
     */
    @Modifying
    @Transactional
    @Query("DELETE FROM SousModules sm WHERE sm.module.projet.projectID = :projectId")
    void deleteByProjectId(@Param("projectId") String projectId);
}