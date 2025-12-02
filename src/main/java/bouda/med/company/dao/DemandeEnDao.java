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

    // Récupérer toutes les demandes de l'utilisateur connecté (encadrant)
    @Query("SELECT d FROM DemandeEn d WHERE d.demandedModel.encadrant.id = :encadrantId")
    List<DemandeEn> findAllByCurrentUser(@Param("encadrantId") String encadrantId);

    // Récupérer les demandes par statut pour l'utilisateur connecté
    @Query("SELECT d FROM DemandeEn d WHERE d.demandedModel.encadrant.id = :encadrantId AND d.acceptation = :status")
    List<DemandeEn> findByCurrentUserAndStatus(@Param("encadrantId") String encadrantId, @Param("status") Boolean status);

    // Récupérer les demandes en cours (acceptation = null) pour l'utilisateur connecté
    @Query("SELECT d FROM DemandeEn d WHERE d.demandedModel.encadrant.id = :encadrantId AND d.acceptation IS NULL")
    List<DemandeEn> findPendingByCurrentUser(@Param("encadrantId") String encadrantId);

    // Récupérer les demandes par module
    @Query("SELECT d FROM DemandeEn d WHERE d.demandedModel.id = :moduleId")
    List<DemandeEn> findByModuleId(@Param("moduleId") String moduleId);

    // Récupérer les demandes par module pour l'utilisateur connecté
    @Query("SELECT d FROM DemandeEn d WHERE d.demandedModel.id = :moduleId AND d.demandedModel.encadrant.id = :encadrantId")
    List<DemandeEn> findByModuleIdAndCurrentUser(@Param("moduleId") String moduleId, @Param("encadrantId") String encadrantId);

    // Récupérer les demandes groupées par modules pour l'utilisateur connecté
    @Query("SELECT d FROM DemandeEn d WHERE d.demandedModel.encadrant.id = :encadrantId ORDER BY d.demandedModel.id, d.date_demande DESC")
    List<DemandeEn> findAllByCurrentUserGroupedByModule(@Param("encadrantId") String encadrantId);

    // Récupérer les demandes groupées par modules et projets
    @Query("SELECT d FROM DemandeEn d WHERE d.demandedModel.encadrant.id = :encadrantId " +
           "ORDER BY d.demandedModel.projet.projectID, d.demandedModel.id, d.date_demande DESC")
    List<DemandeEn> findAllByCurrentUserGroupedByModuleAndProject(@Param("encadrantId") String encadrantId);

}
