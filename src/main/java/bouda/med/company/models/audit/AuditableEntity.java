package bouda.med.company.models.audit;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * Enhanced auditable entity base class that provides comprehensive audit trail capabilities.
 * All entities extending this class will automatically have:
 * - Creation and modification timestamps
 * - User tracking for create/update operations
 * - Soft delete support
 * - Version control for optimistic locking
 * - Automatic audit trail logging via JPA Auditing
 */
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
@Getter 
@Setter
public abstract class AuditableEntity {
    
    // ================ BASIC AUDIT FIELDS ================
    
    @CreatedBy
    @Column(name = "created_by", updatable = false, length = 255)
    private String createdBy;
    
    @CreatedDate
    @Column(name = "created_date", updatable = false)
    private LocalDateTime createdDate;
    
    @LastModifiedBy
    @Column(name = "modified_by", length = 255)
    private String modifiedBy;
    
    @LastModifiedDate
    @Column(name = "modified_date")
    private LocalDateTime modifiedDate;
    
    // ================ SOFT DELETE SUPPORT ================
    
    /**
     * Soft delete flag - when true, entity is considered deleted but remains in database
     */
    @Column(name = "is_deleted", nullable = false)
    private Boolean deleted = false;
    
    /**
     * Timestamp when entity was soft deleted
     */
    @Column(name = "deleted_date")
    private LocalDateTime deletedDate;
    
    /**
     * User who performed the soft delete operation
     */
    @Column(name = "deleted_by", length = 255)
    private String deletedBy;
    
    // ================ VERSION CONTROL ================
    
    /**
     * Version field for optimistic locking
     * Automatically incremented on each update to prevent concurrent modification issues
     */
    @Version
    @Column(name = "version", nullable = false)
    private Long version = 0L;
    
    // ================ ADDITIONAL AUDIT METADATA ================
    
    /**
     * IP address from which the entity was created/modified
     */
    @Column(name = "last_modified_ip", length = 45)
    private String lastModifiedIp;
    
    /**
     * User agent information for the last modification
     */
    @Column(name = "last_modified_user_agent", length = 500)
    private String lastModifiedUserAgent;
    
    /**
     * Session ID for the last modification
     */
    @Column(name = "last_modified_session_id", length = 255)
    private String lastModifiedSessionId;
    
    /**
     * Additional context or reason for the last modification
     */
    @Column(name = "modification_reason", length = 1000)
    private String modificationReason;
    
    // ================ UTILITY METHODS ================
    
    /**
     * Performs soft delete operation
     * Sets deleted flag and populates delete audit fields
     */
    public void softDelete(String deletedBy, String reason) {
        this.deleted = true;
        this.deletedDate = LocalDateTime.now();
        this.deletedBy = deletedBy;
        this.modificationReason = reason != null ? "SOFT_DELETE: " + reason : "SOFT_DELETE";
    }
    
    /**
     * Restores soft deleted entity
     */
    public void restore(String restoredBy, String reason) {
        this.deleted = false;
        this.deletedDate = null;
        this.deletedBy = null;
        this.modifiedBy = restoredBy;
        this.modifiedDate = LocalDateTime.now();
        this.modificationReason = reason != null ? "RESTORE: " + reason : "RESTORE";
    }
    
    /**
     * Checks if entity is soft deleted
     */
    public boolean isDeleted() {
        return Boolean.TRUE.equals(this.deleted);
    }
    
    /**
     * Checks if entity is active (not soft deleted)
     */
    public boolean isActive() {
        return !isDeleted();
    }
    
    /**
     * Gets the entity's creation timestamp
     */
    public LocalDateTime getCreationTimestamp() {
        return this.createdDate;
    }
    
    /**
     * Gets the entity's last modification timestamp
     */
    public LocalDateTime getLastModificationTimestamp() {
        return this.modifiedDate != null ? this.modifiedDate : this.createdDate;
    }
    
    /**
     * Sets modification context information
     */
    public void setModificationContext(String ipAddress, String userAgent, 
                                     String sessionId, String reason) {
        this.lastModifiedIp = ipAddress;
        this.lastModifiedUserAgent = userAgent;
        this.lastModifiedSessionId = sessionId;
        this.modificationReason = reason;
    }
    
    /**
     * Pre-persist callback to ensure proper initialization
     */
    @PrePersist
    protected void prePersist() {
        if (this.deleted == null) {
            this.deleted = false;
        }
        // Ensure version is always initialized (defensive programming)
        if (this.version == null) {
            this.version = 0L;
        }
    }
    
    /**
     * Pre-update callback to update modification timestamp and ensure version is initialized
     */
    @PreUpdate
    protected void preUpdate() {
        // Ensure version is never null (for existing entities that might have null version)
        if (this.version == null) {
            this.version = 0L;
        }
        // Version is automatically handled by JPA
        // Modified date and user are handled by Spring Data JPA auditing
    }
    
    /**
     * Returns a string representation of audit information
     */
    public String getAuditSummary() {
        StringBuilder sb = new StringBuilder();
        sb.append("Created: ").append(createdDate)
          .append(" by ").append(createdBy != null ? createdBy : "SYSTEM");
        
        if (modifiedDate != null && !modifiedDate.equals(createdDate)) {
            sb.append(", Modified: ").append(modifiedDate)
              .append(" by ").append(modifiedBy != null ? modifiedBy : "SYSTEM");
        }
        
        if (isDeleted()) {
            sb.append(", Deleted: ").append(deletedDate)
              .append(" by ").append(deletedBy != null ? deletedBy : "SYSTEM");
        }
        
        sb.append(", Version: ").append(version);
        
        return sb.toString();
    }
}