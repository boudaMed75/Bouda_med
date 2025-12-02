package bouda.med.company.models;

import bouda.med.company.annotation.encryption.EncryptedField;
import bouda.med.company.models.listeners.EncryptionEntityListener;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@EntityListeners(EncryptionEntityListener.class)

public class ObjectifRenion {

    @Id
    private Long id ;
    
    @EncryptedField
    private String name ;
    
}