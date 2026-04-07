package bouda.med.company.dao;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import jakarta.transaction.Transactional;

import bouda.med.company.models.Chapitre;
import bouda.med.company.models.Modules;

@Repository
public interface ChapitreDao extends JpaRepository<Chapitre, String> {

    List<Chapitre> findByStepType(bouda.med.company.models.enums.StepType stepType);

    Optional<Chapitre> findTopByOrderByIdDesc();

    List<Chapitre> findByModule(Modules module);

    List<Chapitre> findByModuleId(String moduleId);

    List<Chapitre> findByModule_Projet_ProjectID(String projectId);

    List<Chapitre> findByModule_Id(String moduleId);

    /**
     * Delete all chapters by module ID
     */
    @Modifying
    @Transactional
    @Query("DELETE FROM Chapitre c WHERE c.module.id = :moduleId")
    void deleteByModuleId(String moduleId);
}