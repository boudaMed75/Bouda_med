package bouda.med.company.dao;

import bouda.med.company.models.SousModules;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface SousModulesDao extends JpaRepository<SousModules, String> {
    List<SousModules> findByModuleId(String moduleId);
    List<SousModules> findByActive(Boolean active);
}
