package bouda.med.company.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import bouda.med.company.models.PeriodePreparation;

@Repository
public interface PeriodePreparationRepository extends JpaRepository<PeriodePreparation, String> {
    List<PeriodePreparation> findByProjetProjectID(String projetId);
}