package bouda.med.company.models;
// File: src/main/java/com/example/proposal/model/ProposalSection.java


import bouda.med.company.annotation.encryption.EncryptedField;
import bouda.med.company.models.listeners.EncryptionEntityListener;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@EntityListeners(EncryptionEntityListener.class)

public class ProposalSection {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @EncryptedField
    private String header;
    
    @EncryptedField
    private String type;
    
    @EncryptedField
    private String status;
    
    @EncryptedField
    private String target;
    
    @Column(name = "section_limit")
    @EncryptedField
    private String limit;
    
    @EncryptedField
    private String reviewer;
}