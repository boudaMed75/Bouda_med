package bouda.med.company.models;

import java.util.List;

import bouda.med.company.annotation.encryption.EncryptedField;
import bouda.med.company.models.audit.AuditableEntity;
import bouda.med.company.models.listeners.EncryptionEntityListener;

import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Id;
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

public class DemandeRenion extends AuditableEntity {

    @Id
    private Long id;

    @EncryptedField
    private String name;

    @EncryptedField
    private String content;

    @EncryptedField
    private String sous_module_id;

    @EncryptedField
    private String status;

}