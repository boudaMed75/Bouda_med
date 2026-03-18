package bouda.med.company.dao.habiit_tracker;

import bouda.med.company.models.habiit_tracker.Habitude;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HabitudeRepository extends JpaRepository<Habitude, Long> {
    List<Habitude> findByCategorieId(Long categorieId);
}
