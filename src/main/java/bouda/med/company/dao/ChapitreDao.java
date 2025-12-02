package bouda.med.company.dao;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import jakarta.transaction.Transactional;

import bouda.med.company.models.Chapitre;
import bouda.med.company.models.SousModules;

@Repository
public interface ChapitreDao extends JpaRepository<Chapitre,String>{

    Optional<Chapitre> findTopByOrderByIdDesc();
    List<Chapitre> findBySousModules(SousModules sousModules);
    List<Chapitre> findBySousModulesId(String sousModuleId);
    
    /**
     * Delete all chapters by sub-module ID
     */
    @Modifying
    @Transactional
    @Query("DELETE FROM Chapitre c WHERE c.sousModules.id = :sousModuleId")
    void deleteBySousModuleId(String sousModuleId);
}