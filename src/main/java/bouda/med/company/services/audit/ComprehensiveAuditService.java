package bouda.med.company.services.audit;

import bouda.med.company.annotation.audit.AuditMethod;
import bouda.med.company.annotation.audit.NoAudit;
import bouda.med.company.models.audit.AuditLog;
import bouda.med.company.repositories.AuditLogRepository;
import bouda.med.company.security.SecurityUtils;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Comprehensive audit service providing manual audit operations and advanced audit queries.
 * This service complements the automatic AOP-based auditing with programmatic audit capabilities.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@AuditMethod(description = "Comprehensive audit service for manual audit operations", includeReturnValue = false)
public class ComprehensiveAuditService {

    private final AuditLogRepository auditLogRepository;
    private final SecurityUtils securityUtils;
    private final ObjectMapper objectMapper;

    // ================ MANUAL AUDIT OPERATIONS ================

    /**
     * Manually log an audit event for entity operations
     */
    public void auditEntityOperation(String entityName, String entityId, AuditLog.AuditAction action, 
                                   Map<String, Object> oldValues, Map<String, Object> newValues) {
        auditEntityOperation(entityName, entityId, action, oldValues, newValues, null);
    }

    /**
     * Manually log an audit event with additional context
     */
    public void auditEntityOperation(String entityName, String entityId, AuditLog.AuditAction action,
                                   Map<String, Object> oldValues, Map<String, Object> newValues, 
                                   String additionalContext) {
        try {
            AuditLog auditLog = AuditLog.builder()
                    .action(action)
                    .entityName(entityName)
                    .entityId(entityId)
                    .changedBy(getCurrentUser())
                    .oldValues(serializeValues(oldValues))
                    .newValues(serializeValues(newValues))
                    .ipAddress(getCurrentIpAddress())
                    .userAgent(getCurrentUserAgent())
                    .sessionId(getCurrentSessionId())
                    .requestId(getCurrentRequestId())
                    .additionalContext(additionalContext)
                    .correlationId(generateCorrelationId())
                    .success(true)
                    .build();

            saveAuditLogAsync(auditLog);
        } catch (Exception e) {
            log.error("Failed to audit entity operation for {}:{}", entityName, entityId, e);
        }
    }

    /**
     * Audit security events (login, logout, access control)
     */
    public void auditSecurityEvent(AuditLog.AuditAction action, String description, boolean success) {
        auditSecurityEvent(action, description, success, null);
    }

    public void auditSecurityEvent(AuditLog.AuditAction action, String description, boolean success, 
                                 Map<String, Object> context) {
        try {
            AuditLog auditLog = AuditLog.builder()
                    .action(action)
                    .entityName("SECURITY")
                    .entityId("N/A")
                    .changedBy(getCurrentUser())
                    .ipAddress(getCurrentIpAddress())
                    .userAgent(getCurrentUserAgent())
                    .sessionId(getCurrentSessionId())
                    .requestId(getCurrentRequestId())
                    .additionalContext(description)
                    .newValues(serializeValues(context))
                    .correlationId(generateCorrelationId())
                    .success(success)
                    .build();

            saveAuditLogAsync(auditLog);
        } catch (Exception e) {
            log.error("Failed to audit security event: {}", action, e);
        }
    }

    /**
     * Audit business operations with custom context
     */
    public void auditBusinessOperation(String operationName, String description, 
                                     Map<String, Object> parameters, boolean success) {
        auditBusinessOperation(operationName, description, parameters, success, null);
    }

    public void auditBusinessOperation(String operationName, String description, 
                                     Map<String, Object> parameters, boolean success, String errorMessage) {
        try {
            AuditLog auditLog = AuditLog.builder()
                    .action(success ? AuditLog.AuditAction.METHOD_SUCCESS : AuditLog.AuditAction.METHOD_ERROR)
                    .entityName("BUSINESS_OPERATION")
                    .entityId(operationName)
                    .changedBy(getCurrentUser())
                    .methodName(operationName)
                    .methodParameters(serializeValues(parameters))
                    .additionalContext(description)
                    .errorMessage(errorMessage)
                    .ipAddress(getCurrentIpAddress())
                    .userAgent(getCurrentUserAgent())
                    .sessionId(getCurrentSessionId())
                    .requestId(getCurrentRequestId())
                    .correlationId(generateCorrelationId())
                    .success(success)
                    .build();

            saveAuditLogAsync(auditLog);
        } catch (Exception e) {
            log.error("Failed to audit business operation: {}", operationName, e);
        }
    }

    // ================ AUDIT RETRIEVAL OPERATIONS ================

    /**
     * Get complete audit history for an entity
     */
    @NoAudit(reason = "Read-only audit query")
    public List<AuditLog> getEntityAuditHistory(String entityName, String entityId) {
        return auditLogRepository.findAuditHistory(entityName, entityId);
    }

    /**
     * Get paginated audit history for an entity
     */
    @NoAudit(reason = "Read-only audit query")
    public Page<AuditLog> getEntityAuditHistory(String entityName, String entityId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return auditLogRepository.findAuditHistory(entityName, entityId, pageable);
    }

    /**
     * Get audit history for a user
     */
    @NoAudit(reason = "Read-only audit query")
    public Page<AuditLog> getUserAuditHistory(String userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return auditLogRepository.findByChangedBy(userId, pageable);
    }

    /**
     * Get recent activities for a user
     */
    @NoAudit(reason = "Read-only audit query")
    public List<AuditLog> getRecentUserActivities(String userId, int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        return auditLogRepository.findRecentActivitiesByUser(userId, pageable);
    }

    /**
     * Search audit logs with filters
     */
    @NoAudit(reason = "Read-only audit query")
    public Page<AuditLog> searchAuditLogs(String entityName, String entityId, String changedBy,
                                         AuditLog.AuditAction action, LocalDateTime start, 
                                         LocalDateTime end, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return auditLogRepository.findAuditLogsWithFilters(entityName, entityId, changedBy, 
                                                          action, start, end, pageable);
    }

    /**
     * Get method call audit trail
     */
    @NoAudit(reason = "Read-only audit query")
    public List<AuditLog> getMethodAuditHistory(String className, String methodName) {
        return auditLogRepository.findByClassAndMethod(className, methodName);
    }

    /**
     * Get audit logs by correlation ID (related operations)
     */
    @NoAudit(reason = "Read-only audit query")
    public List<AuditLog> getRelatedOperations(String correlationId) {
        return auditLogRepository.findByCorrelationId(correlationId);
    }

    /**
     * Get session audit trail
     */
    @NoAudit(reason = "Read-only audit query")
    public List<AuditLog> getSessionAuditTrail(String sessionId) {
        return auditLogRepository.findBySessionId(sessionId);
    }

    // ================ AUDIT ANALYSIS OPERATIONS ================

    /**
     * Get error analysis for a time period
     */
    @NoAudit(reason = "Read-only audit analysis")
    public List<AuditLog> getErrorAnalysis(LocalDateTime start, LocalDateTime end) {
        return auditLogRepository.findErrorsBetween(start, end);
    }

    /**
     * Get performance analysis - slow operations
     */
    @NoAudit(reason = "Read-only audit analysis")
    public List<AuditLog> getSlowOperations(Long thresholdMs) {
        return auditLogRepository.findSlowOperations(thresholdMs);
    }

    /**
     * Get security events analysis
     */
    @NoAudit(reason = "Read-only audit analysis")
    public List<AuditLog> getSecurityEvents(String userId) {
        return auditLogRepository.findSecurityEventsByUser(userId);
    }

    /**
     * Get access denied events for security analysis
     */
    @NoAudit(reason = "Read-only audit analysis")
    public List<AuditLog> getAccessDeniedEvents(LocalDateTime start, LocalDateTime end) {
        return auditLogRepository.findAccessDeniedEvents(start, end);
    }

    /**
     * Get user activity statistics
     */
    @NoAudit(reason = "Read-only audit statistics")
    public List<Object[]> getUserActivityStatistics(LocalDateTime start, LocalDateTime end) {
        return auditLogRepository.getUserActivityStatistics(start, end);
    }

    /**
     * Get daily activity statistics
     */
    @NoAudit(reason = "Read-only audit statistics")
    public List<Object[]> getDailyActivityStatistics(LocalDateTime start, LocalDateTime end) {
        return auditLogRepository.getDailyActivityStatistics(start, end);
    }

    /**
     * Get action statistics
     */
    @NoAudit(reason = "Read-only audit statistics")
    public List<Object[]> getActionStatistics(LocalDateTime start, LocalDateTime end) {
        return auditLogRepository.getActionStatistics(start, end);
    }

    // ================ AUDIT MAINTENANCE OPERATIONS ================

    /**
     * Clean up old audit logs
     */
    @AuditMethod(description = "Audit log cleanup operation")
    @Transactional
    public int cleanupAuditLogs(LocalDateTime cutoffDate) {
        log.info("Cleaning up audit logs older than {}", cutoffDate);
        return auditLogRepository.deleteByTimestampBefore(cutoffDate);
    }

    /**
     * Clean up method call logs (most verbose logs)
     */
    @AuditMethod(description = "Method call logs cleanup")
    @Transactional
    public int cleanupMethodCallLogs(LocalDateTime cutoffDate) {
        log.info("Cleaning up method call logs older than {}", cutoffDate);
        return auditLogRepository.deleteMethodCallLogsBefore(cutoffDate);
    }

    /**
     * Get audit statistics summary
     */
    @NoAudit(reason = "Read-only audit statistics")
    public Map<String, Object> getAuditStatisticsSummary(LocalDateTime start, LocalDateTime end) {
        Map<String, Object> summary = new HashMap<>();
        
        // Total audit logs in period
        List<AuditLog> allLogs = auditLogRepository.findByTimestampBetween(start, end);
        summary.put("totalLogs", allLogs.size());
        
        // Success/Error ratio
        long errorCount = allLogs.stream().filter(log -> !log.getSuccess()).count();
        summary.put("errorCount", errorCount);
        summary.put("successCount", allLogs.size() - errorCount);
        summary.put("errorRate", allLogs.isEmpty() ? 0.0 : (double) errorCount / allLogs.size() * 100);
        
        // Action statistics
        summary.put("actionStatistics", getActionStatistics(start, end));
        
        // User activity statistics
        summary.put("userActivityStatistics", getUserActivityStatistics(start, end));
        
        // Daily activity
        summary.put("dailyActivityStatistics", getDailyActivityStatistics(start, end));
        
        return summary;
    }

    // ================ UTILITY METHODS ================

    @Async("auditTaskExecutor")
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    protected void saveAuditLogAsync(AuditLog auditLog) {
        try {
            auditLogRepository.save(auditLog);
        } catch (Exception e) {
            log.error("Failed to save audit log: {}", e.getMessage());
        }
    }

    private String getCurrentUser() {
        try {
            return securityUtils.getCurrentUserId().orElse("SYSTEM");
        } catch (Exception e) {
            return "UNKNOWN";
        }
    }

    private String getCurrentIpAddress() {
        try {
            HttpServletRequest request = getCurrentRequest();
            if (request != null) {
                String xForwardedFor = request.getHeader("X-Forwarded-For");
                if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
                    return xForwardedFor.split(",")[0].trim();
                }
                return request.getRemoteAddr();
            }
        } catch (Exception e) {
            log.debug("Could not get IP address: {}", e.getMessage());
        }
        return null;
    }

    private String getCurrentUserAgent() {
        try {
            HttpServletRequest request = getCurrentRequest();
            return request != null ? request.getHeader("User-Agent") : null;
        } catch (Exception e) {
            return null;
        }
    }

    private String getCurrentSessionId() {
        try {
            HttpServletRequest request = getCurrentRequest();
            return request != null && request.getSession(false) != null ? 
                   request.getSession(false).getId() : null;
        } catch (Exception e) {
            return null;
        }
    }

    private String getCurrentRequestId() {
        try {
            HttpServletRequest request = getCurrentRequest();
            if (request != null) {
                String requestId = request.getHeader("X-Request-ID");
                return requestId != null ? requestId : UUID.randomUUID().toString();
            }
        } catch (Exception e) {
            // Fall through to generate new ID
        }
        return UUID.randomUUID().toString();
    }

    private HttpServletRequest getCurrentRequest() {
        try {
            ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            return attrs != null ? attrs.getRequest() : null;
        } catch (Exception e) {
            return null;
        }
    }

    private String serializeValues(Map<String, Object> values) {
        if (values == null || values.isEmpty()) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(values);
        } catch (JsonProcessingException e) {
            return "[SERIALIZATION_ERROR: " + e.getMessage() + "]";
        }
    }

    private String generateCorrelationId() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 16);
    }
}