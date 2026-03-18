package bouda.med.company.dao;

import bouda.med.company.models.ProgressionPedagogique;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProgressionPedagogiqueDao extends JpaRepository<ProgressionPedagogique, String> {

    @Query("SELECT p FROM ProgressionPedagogique p WHERE p.suiviSeance.seancePlanifiee.module.id = :moduleId ORDER BY p.suiviSeance.dateReelle DESC LIMIT 1")
    Optional<ProgressionPedagogique> findLastProgressionForModule(@Param("moduleId") String moduleId);

}
