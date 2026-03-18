package bouda.med.company.dao.habiit_tracker;

import bouda.med.company.models.habiit_tracker.JalonEtSerie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface JalonEtSerieRepository extends JpaRepository<JalonEtSerie, Long> {
    Optional<JalonEtSerie> findByHabitudeId(Long habitudeId);
}
