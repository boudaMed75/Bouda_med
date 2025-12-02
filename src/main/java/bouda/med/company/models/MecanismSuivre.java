package bouda.med.company.models;

import java.util.Date;
import java.util.UUID;

import bouda.med.company.annotation.encryption.EncryptedField;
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

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@EntityListeners(EncryptionEntityListener.class)
public class MecanismSuivre {

    @Id
    private String id;

    @EncryptedField
    private String title;
    
    @EncryptedField
    private String description;
    
    @EncryptedField
    private Date dateFinish;
    
    @EncryptedField
    private Boolean isFinished;
    
    @EncryptedField
    private Boolean isFailed;

    @ManyToOne
    @JoinColumn(name = "result_id")
    private ResultatRenion result;


    @PrePersist
    public void generateId() {
        this.id = UUID.randomUUID().toString();
    }
}