package bouda.med.company.models;

import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnore;

import bouda.med.company.annotation.encryption.EncryptedField;
import bouda.med.company.models.audit.AuditableEntity;
import bouda.med.company.models.listeners.EncryptionEntityListener;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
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

public class Chapitre extends AuditableEntity {

    
    @Id
    private String id;
    
    @EncryptedField
    private String name ;

    @EncryptedField
    @Column(columnDefinition = "LONGTEXT")
    private String description ;
    
    @EncryptedField
    @Column(columnDefinition = "LONGTEXT")
    private String chapitreContent;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "sous_module_id")
    private SousModules sousModules;


    @OneToMany(mappedBy = "chapitre",fetch = FetchType.LAZY,cascade = CascadeType.ALL)
    private List<Taches> taches;

    @PrePersist
    public void generateId() {
        this.id = UUID.randomUUID().toString();
    }
    
}