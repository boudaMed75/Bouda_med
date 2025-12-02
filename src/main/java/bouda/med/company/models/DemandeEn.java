package bouda.med.company.models;

import java.util.Date;
import java.util.List;
import java.util.UUID;

import bouda.med.company.annotation.encryption.EncryptedField;
import bouda.med.company.exception.InvalidDataException;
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
public class DemandeEn {

    @Id
    private String id;

    @EncryptedField
    private String titre;

    @EncryptedField
    private String description; 

    @EncryptedField
    private Date date_demande; 

    @Column(name = "acceptation", nullable = true)
    @EncryptedField
    private Boolean acceptation;

    @EncryptedField
    private Date date_acceptation;
    
    // Ajout du type de demande
    @EncryptedField
    private TypeDemande typeDemande;

    // Réunion
    @ManyToOne
    @JoinColumn(name = "renion_id")
    private Renion demandeRenion;

    // MODULE
    @ManyToOne
    @JoinColumn(name = "module_id")
    private Modules demandedModel;

    // RESULT
    @OneToMany(mappedBy = "resDemande", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<ResultatRenion> resultatRenions;

   @PrePersist
   public void generateId() {
        
        
        if (demandeRenion != null && demandeRenion.getDate() != null) {
            Date dateReunion = demandeRenion.getDate();
            Date maintenant = new Date();
            
            
            long differenceMs = dateReunion.getTime() - maintenant.getTime();
            long differenceJours = differenceMs / (1000 * 60 * 60 * 24);
            
            // if (differenceJours < 2) {
            //     throw new InvalidDataException("La demande doit être ajoutée au moins 2 jours avant la réunion. "
            //         + "Date de réunion: " + dateReunion + ", Date actuelle: " + maintenant);
            // }
        }

        this.id = UUID.randomUUID().toString();
    }


    // Enum pour les types de demande
    public enum TypeDemande {
        URGENT,
        NORMAL
    }
}