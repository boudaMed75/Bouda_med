package bouda.med.company.repositories.examples;

import bouda.med.company.models.examples.SmartEncryptedUserExample;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for EncryptedUserExample entities.
 * 
 * This repository demonstrates how to work with encrypted entities.
 * Note: Since fields are encrypted, direct database queries on encrypted
 * fields won't work as expected. You'll need to load entities and filter
 * them in application code, or use specialized encrypted search approaches.
 * 
 * @author Bouda Med System
 * @since 1.0
 */
@Repository
public interface EncryptedUserRepository extends JpaRepository<SmartEncryptedUserExample, String> {
    
    /**
     * Find by public (non-encrypted) fields - these work normally
     */
    List<SmartEncryptedUserExample> findByDepartment(String department);
    
    List<SmartEncryptedUserExample> findByPublicName(String publicName);
    
    List<SmartEncryptedUserExample> findByOfficeLocation(String officeLocation);
    
    /**
     * Custom queries using non-encrypted fields
     */
    @Query("SELECT u FROM SmartEncryptedUserExample u WHERE u.department = :department AND u.officeLocation = :location")
    List<SmartEncryptedUserExample> findByDepartmentAndLocation(@Param("department") String department, 
                                                               @Param("location") String location);
    
    /**
     * Note: Queries on encrypted fields won't work as expected because
     * the database contains encrypted values. Examples of what NOT to do:
     * 
     * // DON'T DO THIS - won't work with encrypted fields:
     * // List<SmartEncryptedUserExample> findByEmail(String email);
     * // List<SmartEncryptedUserExample> findByIsVip(Boolean isVip);
     * 
     * For searching encrypted fields, you need to:
     * 1. Load all entities and filter in application code
     * 2. Use indexed searching with deterministic encryption
     * 3. Implement custom search strategies
     */
    
    /**
     * Get all active (non-deleted) users
     */
    @Query("SELECT u FROM SmartEncryptedUserExample u WHERE u.deleted = false")
    List<SmartEncryptedUserExample> findAllActive();
    
    /**
     * Find users by creation date range (using audit fields)
     */
    @Query("SELECT u FROM SmartEncryptedUserExample u WHERE u.createdDate BETWEEN :startDate AND :endDate")
    List<SmartEncryptedUserExample> findByCreatedDateBetween(
        @Param("startDate") java.time.LocalDateTime startDate,
        @Param("endDate") java.time.LocalDateTime endDate
    );
}