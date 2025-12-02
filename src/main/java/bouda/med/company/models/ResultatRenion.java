package bouda.med.company.models;

import java.sql.Date;
import java.util.List;
import java.util.UUID;

import org.hibernate.annotations.ManyToAny;

import bouda.med.company.annotation.encryption.EncryptedField;
import bouda.med.company.models.listeners.EncryptionEntityListener;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.FetchType;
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

public class ResultatRenion {

    @Id
    private String id;

    @EncryptedField
    private String title ;

    @EncryptedField
    private String description ; 

    @Column(name = "date_start") // This maintains compatibility with your database column
    @EncryptedField
    private Date dateStart;

    @Column(name = "end_dates")
    @EncryptedField
    private Date dateEnd ;

    

    // Demande
    @ManyToOne
    @JoinColumn(name = "demande_id")
    private DemandeEn resDemande ;

    // MECANISME A SUIVRE
    @OneToMany(mappedBy = "result",fetch = FetchType.LAZY,cascade = CascadeType.ALL)
    private List<MecanismSuivre> mecanismSuivres;

    @PrePersist
    public void generateId() {
        this.id = UUID.randomUUID().toString();
    }
    
}