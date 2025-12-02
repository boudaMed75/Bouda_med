package bouda.med.company.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import bouda.med.company.models.Modules;
import bouda.med.company.models.SousModules;
import io.lettuce.core.dynamic.annotation.Param;

import java.util.List;
import java.util.Optional;


@Repository
public interface SousModuleDao extends JpaRepository<SousModules,String>{
    List<SousModules> findByModule(Modules module);
    List<SousModules> findByModuleId(String id);
    Optional<SousModules> findTopByOrderByIdDesc();
    
    @Query("SELECT sm FROM SousModules sm WHERE sm.module.projet.id = :projetId")
    List<SousModules> findByProjetId(@Param("projetId") String projetId);
}
