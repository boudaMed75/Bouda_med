package bouda.med.company.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import bouda.med.company.models.PeriodeExamen;

@Repository
public interface PeriodeExamenRepository extends JpaRepository<PeriodeExamen, String> {
    List<PeriodeExamen> findByProjetProjectID(String projetId);
}