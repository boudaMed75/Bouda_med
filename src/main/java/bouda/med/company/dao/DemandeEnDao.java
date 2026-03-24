package bouda.med.company.dao;

import bouda.med.company.models.DemandeEn;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DemandeEnDao extends JpaRepository<DemandeEn, String> {
    List<DemandeEn> findByAcceptationIsFalse();
    List<DemandeEn> findByDemandeRenionId(String renionId);

    List<DemandeEn> findByDemandeRenionIdAndDemandedModelEncadrantId(String renionId, String encadrantId);


    @Query("SELECT d FROM DemandeEn d " +
           "WHERE d.demandeRenion.id = :renionId " +
           "AND d.demandedModel.encadrant.id = :encadrantId")
    List<DemandeEn> findByReunionIdAndEncadrantId(
        @Param("renionId") String renionId,
        @Param("encadrantId") String encadrantId
    );


     @Query(value = "SELECT * FROM demande_en d " +
                   "WHERE d.renion_id = :renionId " +
                   "AND d.module_id IN ( " +
                   "    SELECT id FROM modules m WHERE m.user_id = :encadrantId " +
                   ")",
           nativeQuery = true)
    List<DemandeEn> findByReunionAndEncadrantNative(
        @Param("renionId") String renionId,
        @Param("encadrantId") String encadrantId
    );

}
