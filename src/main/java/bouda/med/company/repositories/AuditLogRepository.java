package bouda.med.company.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import bouda.med.company.models.audit.AuditLog;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    // Basic entity queries
    List<AuditLog> findByEntityNameAndEntityId(String entityName, String entityId);
    
    Page<AuditLog> findByEntityNameAndEntityId(String entityName, String entityId, Pageable pageable);
    
    List<AuditLog> findByChangedBy(String changedBy);
    
    Page<AuditLog> findByChangedBy(String changedBy, Pageable pageable);
    
    List<AuditLog> findByAction(AuditLog.AuditAction action);
    
    Page<AuditLog> findByAction(AuditLog.AuditAction action, Pageable pageable);
    
    // Time-based queries
    Page<AuditLog> findByTimestampBetween(LocalDateTime start, LocalDateTime end, Pageable pageable);
    
    List<AuditLog> findByTimestampBetween(LocalDateTime start, LocalDateTime end);
    
    // Method auditing queries
    @Query("SELECT a FROM AuditLog a WHERE a.className = :className AND a.methodName = :methodName ORDER BY a.timestamp DESC")
    List<AuditLog> findByClassAndMethod(@Param("className") String className, 
                                       @Param("methodName") String methodName);
    
    @Query("SELECT a FROM AuditLog a WHERE a.className = :className ORDER BY a.timestamp DESC")
    Page<AuditLog> findByClassName(@Param("className") String className, Pageable pageable);
    
    @Query("SELECT a FROM AuditLog a WHERE a.correlationId = :correlationId ORDER BY a.timestamp ASC")
    List<AuditLog> findByCorrelationId(@Param("correlationId") String correlationId);
    
    @Query("SELECT a FROM AuditLog a WHERE a.sessionId = :sessionId ORDER BY a.timestamp DESC")
    List<AuditLog> findBySessionId(@Param("sessionId") String sessionId);
    
    @Query("SELECT a FROM AuditLog a WHERE a.requestId = :requestId ORDER BY a.timestamp ASC")
    List<AuditLog> findByRequestId(@Param("requestId") String requestId);
    
    // Success/Error analysis
    @Query("SELECT a FROM AuditLog a WHERE a.success = false AND a.timestamp BETWEEN :start AND :end ORDER BY a.timestamp DESC")
    List<AuditLog> findErrorsBetween(@Param("start") LocalDateTime start, 
                                    @Param("end") LocalDateTime end);
    
    @Query("SELECT a FROM AuditLog a WHERE a.success = false AND a.changedBy = :user ORDER BY a.timestamp DESC")
    List<AuditLog> findErrorsByUser(@Param("user") String user);
    
    // Performance analysis
    @Query("SELECT a FROM AuditLog a WHERE a.executionTimeMs > :threshold ORDER BY a.executionTimeMs DESC")
    List<AuditLog> findSlowOperations(@Param("threshold") Long thresholdMs);
    
    @Query("SELECT AVG(a.executionTimeMs) FROM AuditLog a WHERE a.className = :className AND a.methodName = :methodName AND a.executionTimeMs IS NOT NULL")
    Optional<Double> getAverageExecutionTime(@Param("className") String className, 
                                           @Param("methodName") String methodName);
    
    // Comprehensive audit history
    @Query("SELECT a FROM AuditLog a WHERE a.entityName = :entityName AND a.entityId = :entityId ORDER BY a.timestamp DESC")
    List<AuditLog> findAuditHistory(@Param("entityName") String entityName, 
                                   @Param("entityId") String entityId);
    
    @Query("SELECT a FROM AuditLog a WHERE a.entityName = :entityName AND a.entityId = :entityId ORDER BY a.timestamp DESC")
    Page<AuditLog> findAuditHistory(@Param("entityName") String entityName, 
                                   @Param("entityId") String entityId, Pageable pageable);
    
    // Latest changes
    @Query("SELECT a FROM AuditLog a WHERE a.entityName = :entityName AND a.entityId = :entityId AND a.action IN ('CREATE', 'UPDATE', 'DELETE') ORDER BY a.timestamp DESC")
    List<AuditLog> findLatestEntityChanges(@Param("entityName") String entityName, 
                                          @Param("entityId") String entityId, Pageable pageable);
    
    // Security and access tracking
    @Query("SELECT a FROM AuditLog a WHERE a.action IN ('ACCESS_GRANTED', 'ACCESS_DENIED') AND a.changedBy = :user ORDER BY a.timestamp DESC")
    List<AuditLog> findSecurityEventsByUser(@Param("user") String user);
    
    @Query("SELECT a FROM AuditLog a WHERE a.action = 'ACCESS_DENIED' AND a.timestamp BETWEEN :start AND :end ORDER BY a.timestamp DESC")
    List<AuditLog> findAccessDeniedEvents(@Param("start") LocalDateTime start, 
                                         @Param("end") LocalDateTime end);
    
    // IP and session analysis
    @Query("SELECT DISTINCT a.ipAddress FROM AuditLog a WHERE a.changedBy = :user AND a.timestamp BETWEEN :start AND :end")
    List<String> findDistinctIpAddressesByUser(@Param("user") String user, 
                                              @Param("start") LocalDateTime start, 
                                              @Param("end") LocalDateTime end);
    
    @Query("SELECT a FROM AuditLog a WHERE a.ipAddress = :ipAddress ORDER BY a.timestamp DESC")
    Page<AuditLog> findByIpAddress(@Param("ipAddress") String ipAddress, Pageable pageable);
    
    // Statistical queries
    @Query("SELECT a.action, COUNT(a) FROM AuditLog a WHERE a.timestamp BETWEEN :start AND :end GROUP BY a.action")
    List<Object[]> getActionStatistics(@Param("start") LocalDateTime start, 
                                      @Param("end") LocalDateTime end);
    
    @Query("SELECT a.changedBy, COUNT(a) FROM AuditLog a WHERE a.timestamp BETWEEN :start AND :end GROUP BY a.changedBy ORDER BY COUNT(a) DESC")
    List<Object[]> getUserActivityStatistics(@Param("start") LocalDateTime start, 
                                            @Param("end") LocalDateTime end);
    
    @Query("SELECT DATE(a.timestamp), COUNT(a) FROM AuditLog a WHERE a.timestamp BETWEEN :start AND :end GROUP BY DATE(a.timestamp) ORDER BY DATE(a.timestamp)")
    List<Object[]> getDailyActivityStatistics(@Param("start") LocalDateTime start, 
                                             @Param("end") LocalDateTime end);
    
    // Recent activities
    @Query("SELECT a FROM AuditLog a WHERE a.changedBy = :user ORDER BY a.timestamp DESC")
    List<AuditLog> findRecentActivitiesByUser(@Param("user") String user, Pageable pageable);
    
    @Query("SELECT a FROM AuditLog a WHERE a.entityName = :entityName ORDER BY a.timestamp DESC")
    List<AuditLog> findRecentActivitiesByEntityType(@Param("entityName") String entityName, Pageable pageable);
    
    // Search queries
    @Query("SELECT a FROM AuditLog a WHERE " +
           "(:entityName IS NULL OR a.entityName = :entityName) AND " +
           "(:entityId IS NULL OR a.entityId = :entityId) AND " +
           "(:changedBy IS NULL OR a.changedBy LIKE %:changedBy%) AND " +
           "(:action IS NULL OR a.action = :action) AND " +
           "(:start IS NULL OR a.timestamp >= :start) AND " +
           "(:end IS NULL OR a.timestamp <= :end) " +
           "ORDER BY a.timestamp DESC")
    Page<AuditLog> findAuditLogsWithFilters(
            @Param("entityName") String entityName,
            @Param("entityId") String entityId,
            @Param("changedBy") String changedBy,
            @Param("action") AuditLog.AuditAction action,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end,
            Pageable pageable);
    
    // Clean up operations
    @Modifying
    @Transactional
    @Query("DELETE FROM AuditLog a WHERE a.timestamp < :cutoff")
    int deleteByTimestampBefore(@Param("cutoff") LocalDateTime cutoff);
    
    @Modifying
    @Transactional
    @Query("DELETE FROM AuditLog a WHERE a.action = 'METHOD_CALL' AND a.timestamp < :cutoff")
    int deleteMethodCallLogsBefore(@Param("cutoff") LocalDateTime cutoff);
    
    // Count queries for pagination
    @Query("SELECT COUNT(a) FROM AuditLog a WHERE a.entityName = :entityName AND a.entityId = :entityId")
    long countByEntityNameAndEntityId(@Param("entityName") String entityName, 
                                     @Param("entityId") String entityId);
    
    @Query("SELECT COUNT(a) FROM AuditLog a WHERE a.changedBy = :user AND a.timestamp BETWEEN :start AND :end")
    long countByUserAndDateRange(@Param("user") String user, 
                                @Param("start") LocalDateTime start, 
                                @Param("end") LocalDateTime end);
}