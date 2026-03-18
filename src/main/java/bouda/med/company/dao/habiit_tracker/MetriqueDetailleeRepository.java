package bouda.med.company.dao.habiit_tracker;

import bouda.med.company.models.habiit_tracker.MetriqueDetaillee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MetriqueDetailleeRepository extends JpaRepository<MetriqueDetaillee, Long> {
    List<MetriqueDetaillee> findBySuiviQuotidienId(Long suiviQuotidienId);
}
