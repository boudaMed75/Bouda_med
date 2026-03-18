package bouda.med.company.dao;

import bouda.med.company.models.TravauxDiriges;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TravauxDirigesDao extends JpaRepository<TravauxDiriges, String> {
    List<TravauxDiriges> findBySousModulesId(String sousModulesId);
}
