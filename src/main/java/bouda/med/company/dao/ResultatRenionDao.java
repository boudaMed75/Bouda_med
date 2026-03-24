package bouda.med.company.dao;

import bouda.med.company.models.ResultatRenion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.util.List;

@Repository
public interface ResultatRenionDao extends JpaRepository<ResultatRenion, String> {
    
    List<ResultatRenion> findByResDemandeId(String demandeId);
    
    List<ResultatRenion> findByDateStartBetween(Date startDate, Date endDate);
    
    List<ResultatRenion> findByTitleContainingIgnoreCase(String title);
    
    List<ResultatRenion> findByDescriptionContainingIgnoreCase(String description);
    
    @Query("SELECT r FROM ResultatRenion r WHERE r.dateStart >= :startDate AND r.dateEnd <= :endDate")
    List<ResultatRenion> findByDateRange(@Param("startDate") Date startDate, @Param("endDate") Date endDate);
    
    @Query("SELECT r FROM ResultatRenion r WHERE r.title LIKE %:keyword% OR r.description LIKE %:keyword%")
    List<ResultatRenion> searchByKeyword(@Param("keyword") String keyword);
    
    @Query("SELECT COUNT(r) FROM ResultatRenion r WHERE r.resDemande.id = :demandeId")
    Long countByDemandeId(@Param("demandeId") String demandeId);
}