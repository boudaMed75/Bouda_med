package bouda.med.company.dao.habiit_tracker;

import bouda.med.company.models.habiit_tracker.SuiviQuotidien;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface SuiviQuotidienRepository extends JpaRepository<SuiviQuotidien, Long> {
    List<SuiviQuotidien> findByHabitudeId(Long habitudeId);

    Optional<SuiviQuotidien> findByHabitudeIdAndDateSuivi(Long habitudeId, LocalDate dateSuivi);

    boolean existsByHabitudeIdAndDateSuivi(Long habitudeId, LocalDate dateSuivi);
}
