package bouda.med.company.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;
import java.util.UUID;

import bouda.med.company.user.User;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "module_certificates")
public class ModuleCertificate {

    @Id
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "module_id")
    private Modules module;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "encadrant_id")
    private User encadrant;

    private String token;
    private Date issuedAt;
    private Date expiresAt;
    private Boolean isActive;

    @Enumerated(EnumType.STRING)
    private CertificatePermission permissions;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approved_by")
    private User approvedBy; // Chef de projet qui a approuvé

    private Date approvedAt;
    private String requestReason;

    @Enumerated(EnumType.STRING)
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

    // Manual getters to workaround Lombok issues
    public String getId() {
        return id;
    }

    public Modules getModule() {
        return module;
    }

    public User getEncadrant() {
        return encadrant;
    }

    public String getToken() {
        return token;
    }

    public Date getIssuedAt() {
        return issuedAt;
    }

    public Date getExpiresAt() {
        return expiresAt;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public CertificatePermission getPermissions() {
        return permissions;
    }

    public User getApprovedBy() {
        return approvedBy;
    }

    public Date getApprovedAt() {
        return approvedAt;
    }

    public String getRequestReason() {
        return requestReason;
    }

    public CertificateStatus getStatus() {
        return status;
    }

    public CertificateRequest getCertificateRequest() {
        return certificateRequest;
    }

}
