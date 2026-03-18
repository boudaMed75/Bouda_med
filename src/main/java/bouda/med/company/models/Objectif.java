package bouda.med.company.models;

import java.util.List;
import java.util.UUID;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import bouda.med.company.annotation.encryption.EncryptedField;
import bouda.med.company.models.audit.AuditableEntity;
import bouda.med.company.models.listeners.EncryptionEntityListener;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@EntityListeners(EncryptionEntityListener.class)

public class Objectif extends AuditableEntity {

    @Id
    private String id;

    @EncryptedField
    private String titre;

    @EncryptedField
    private String description;

    @ManyToOne
    @JoinColumn(name = "renion_id")
    private Renion objRenion;

    // RESOLUTION
    @OneToMany(mappedBy = "objectif", cascade = CascadeType.ALL)
    private List<Resolution> resolutions;

    @PrePersist
    public void generateId() {
        this.id = UUID.randomUUID().toString();
    }

}