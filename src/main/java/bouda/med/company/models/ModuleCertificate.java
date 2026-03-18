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
@Table(name = "module_certificates")
public class ModuleCertificate extends AuditableEntity {

    @Id
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "module_id")
    private Modules module;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "encadrant_id")
    private User encadrant;

    @EncryptedField
    private String token;

    @EncryptedField
    private Date issuedAt;

    @EncryptedField
    private Date expiresAt;

    @EncryptedField
    private Boolean isActive;

    @Enumerated(EnumType.STRING)
    @EncryptedField
    private CertificatePermission permissions;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approved_by")
    private User approvedBy; // Chef de projet qui a approuvé

    @EncryptedField
    private Date approvedAt;

    @EncryptedField
    private String requestReason;

    @Enumerated(EnumType.STRING)
    @EncryptedField
    private CertificateStatus status;

    @OneToOne
    @JoinColumn(name = "request_id")
    private CertificateRequest certificateRequest;

    @PrePersist
    public void prePersist() {
        this.id = UUID.randomUUID().toString();

    }

    public boolean isValid() {
        return isActive &&
                status == CertificateStatus.APPROVED &&
                expiresAt.after(new Date()) &&
                isModuleInActiveProject(); // Projet doit être actif
    }

    private boolean isModuleInActiveProject() {
        return module.getProjet() != null &&
                new Date().after(module.getProjet().getStart_date()) &&
                new Date().before(module.getProjet().getEnd_date());
    }
}