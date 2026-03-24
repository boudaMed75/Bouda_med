package bouda.med.company.repositories;


import bouda.med.company.models.ModuleCertificate;
import bouda.med.company.models.Modules;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public interface ModuleCertificateRepository extends JpaRepository<ModuleCertificate, String> {
    
    @Query("SELECT c FROM ModuleCertificate c WHERE c.module.id = :moduleId " +
           "AND c.encadrant.id = :userId AND  c.status = 'APPROVED' " +
           "AND c.expiresAt > :now ")
    Optional<ModuleCertificate> findActiveCertificateForUserAndModule(
        @Param("moduleId") String moduleId, 
        @Param("userId") String userId, 
        @Param("now") Date now);
    
    @Query("SELECT c FROM ModuleCertificate c WHERE c.encadrant.id = :userId " +
           "AND c.status = 'APPROVED' AND c.expiresAt > :now "
           )
    List<ModuleCertificate> findActiveCertificatesForUser(
        @Param("userId") String userId, 
        @Param("now") Date now);
    
    @Query("SELECT c.module FROM ModuleCertificate c WHERE c.encadrant.id = :userId " +
           "AND c.isActive = true AND c.status = 'APPROVED' AND c.expiresAt > :now " 
        )
    List<Modules> findAccessibleModulesForUser(
        @Param("userId") String userId, 
        @Param("now") Date now);
    
    @Query("SELECT c FROM ModuleCertificate c WHERE c.module.id = :moduleId " +
           "AND c.isActive = true AND c.status = 'APPROVED' AND c.expiresAt > :now " +
           "AND c.module.is_active = true")
    List<ModuleCertificate> findActiveCertificatesForModule(
        @Param("moduleId") String moduleId, 
        @Param("now") Date now);
    
    @Modifying
    @Query("UPDATE ModuleCertificate c SET c.isActive = false, c.status = 'EXPIRED' WHERE c.expiresAt < :now")
    void deactivateExpiredCertificates(@Param("now") Date now);
}