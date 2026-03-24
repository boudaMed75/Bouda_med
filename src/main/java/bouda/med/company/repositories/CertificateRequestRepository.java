package bouda.med.company.repositories;

import bouda.med.company.models.CertificateRequest;
import bouda.med.company.models.RequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public interface CertificateRequestRepository extends JpaRepository<CertificateRequest, String> {
    
    List<CertificateRequest> findByModuleId(String moduleId);
    
    List<CertificateRequest> findByEncadrantId(String encadrantId);
    
    List<CertificateRequest> findByModuleIdAndStatus(String moduleId, RequestStatus status);
    
    Optional<CertificateRequest> findByModuleIdAndEncadrantIdAndStatus(
        String moduleId, String encadrantId, RequestStatus status);
    
    @Query("SELECT cr FROM CertificateRequest cr WHERE cr.module.projet.chef.id = :chefId AND cr.status = 'PENDING'")
    List<CertificateRequest> findPendingRequestsForChef(@Param("chefId") String chefId);
    
    @Query("SELECT cr FROM CertificateRequest cr WHERE cr.encadrant.id = :encadrantId AND cr.status = 'PENDING'")
    List<CertificateRequest> findPendingRequestsByEncadrant(@Param("encadrantId") String encadrantId);
    
    @Modifying
    @Query("DELETE FROM CertificateRequest cr WHERE cr.requestedAt < :date AND cr.status = 'PENDING'")
    void deleteOldPendingRequests(@Param("date") Date date);
}