package bouda.med.company.dao.habiit_tracker;

import bouda.med.company.models.habiit_tracker.Planification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PlanificationRepository extends JpaRepository<Planification, Long> {
    Optional<Planification> findByHabitudeId(Long habitudeId);
}
