package bouda.med.company.dao;

import bouda.med.company.models.SuiviSeance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SuiviSeanceDao extends JpaRepository<SuiviSeance, String> {
}
