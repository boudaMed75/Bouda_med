package bouda.med.company.dao;

import bouda.med.company.models.TravauxPratiques;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TravauxPratiquesDao extends JpaRepository<TravauxPratiques, String> {
    List<TravauxPratiques> findBySousModulesId(String sousModulesId);
}
