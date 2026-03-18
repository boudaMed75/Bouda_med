package bouda.med.company.models;

import java.util.UUID;

import bouda.med.company.annotation.encryption.EncryptedField;
import bouda.med.company.models.audit.AuditableEntity;
import bouda.med.company.models.listeners.EncryptionEntityListener;

import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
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

public class Resolution extends AuditableEntity {

    @Id
    private String id;

    @EncryptedField
    private String title;

    @EncryptedField
    private String description;

    // RENION

    @ManyToOne
    @JoinColumn(name = "objectif_id")
    private Objectif objectif;

    @PrePersist
    public void generateId() {
        this.id = UUID.randomUUID().toString();
    }

}