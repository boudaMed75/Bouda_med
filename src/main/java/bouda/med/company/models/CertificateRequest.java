package bouda.med.company.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;
import java.util.UUID;

import bouda.med.company.annotation.encryption.EncryptedField;
import bouda.med.company.models.audit.AuditableEntity;
import bouda.med.company.models.listeners.EncryptionEntityListener;
import bouda.med.company.user.User;

import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@EntityListeners(EncryptionEntityListener.class)
@Table(name = "certificate_requests")
public class CertificateRequest extends AuditableEntity {

    @Id
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "module_id")
    private Modules module;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "encadrant_id")
    private User encadrant;

    @EncryptedField
    private Date requestedAt;

    @EncryptedField
    private String reason;

    @EncryptedField
    private Date desiredExpiration;

    @Enumerated(EnumType.STRING)
    @EncryptedField
    private CertificatePermission requestedPermission;

    @Enumerated(EnumType.STRING)
    @EncryptedField
    private RequestStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewed_by")
    private User reviewedBy;

    @EncryptedField
    private Date reviewedAt;

    @EncryptedField
    private String reviewComments;

    @OneToOne(mappedBy = "certificateRequest", cascade = CascadeType.ALL)
    private ModuleCertificate certificate;

    @PrePersist
    public void prePersist() {
        this.id = UUID.randomUUID().toString();
        this.requestedAt = new Date();
        this.status = RequestStatus.PENDING;
    }
}