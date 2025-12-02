package bouda.med.company.models;


import bouda.med.company.annotation.encryption.EncryptedField;
import bouda.med.company.models.audit.AuditableEntity;
import bouda.med.company.models.listeners.EncryptionEntityListener;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@EntityListeners(EncryptionEntityListener.class)

public class Taches extends AuditableEntity { // Étendez AuditableEntity
    
    @Id
    private String id;

    private int tacheOrder; 
    
    @EncryptedField
    private String name;
    
    @EncryptedField
    private String description;
    
    private Boolean completed;
    
    // Companion field for encryption of Boolean completed
    @EncryptedField
    private String completed_encrypted;

    @EncryptedField
    private LocalDateTime dateValidation;


    @Lob
    @Column(name = "markdown_content", columnDefinition = "LONGTEXT")
    @EncryptedField
    private String markdownContent;

    @PrePersist
    public void generateId() {
        this.id = UUID.randomUUID().toString();
    }
    
    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "chapitre_id")
    private Chapitre chapitre;
}