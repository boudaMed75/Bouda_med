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
@Table(name = "certificate_requests")
public class CertificateRequest {
    
    @Id
    private String id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "module_id")
    private Modules module;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "encadrant_id")
    private User encadrant;
    
    private Date requestedAt;
    private String reason;
    private Date desiredExpiration;
    
    @Enumerated(EnumType.STRING)
    private CertificatePermission requestedPermission;
    
    @Enumerated(EnumType.STRING)
    private RequestStatus status;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewed_by")
    private User reviewedBy;
    
    private Date reviewedAt;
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
