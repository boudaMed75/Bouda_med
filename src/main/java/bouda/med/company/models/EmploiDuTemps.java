package bouda.med.company.models;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnore;

import bouda.med.company.annotation.encryption.EncryptedField;
import bouda.med.company.models.audit.AuditableEntity;
import bouda.med.company.models.listeners.EncryptionEntityListener;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Entity
@EntityListeners(EncryptionEntityListener.class)
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = true, exclude = {"projet", "seances"})
@ToString(exclude = {"projet", "seances"})
public class EmploiDuTemps extends AuditableEntity {
    
    @Id
    private String id;
    
    @Column(nullable = false)
    @EncryptedField
    private String nom;
    
    @Column(length = 500)
    @EncryptedField
    private String description;
    
    @Column(name = "date_debut", nullable = false)
    @EncryptedField
    private Date dateDebut;
    
    @Column(name = "date_fin", nullable = false) 
    @EncryptedField
    private Date dateFin;
    
    @Column(name = "est_actif", nullable = false)
    @EncryptedField
    private Boolean estActif = true;
    
    // Relation avec le projet (One-to-One bidirectionnelle)
    @JsonIgnore
    @OneToOne
    @JoinColumn(name = "projet_id")
    private Projet projet;
    
    // Liste des séances (7h00 à 23h00)
    @OneToMany(mappedBy = "emploiDuTemps", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Seance> seances = new ArrayList<>();
    
    @PrePersist
    public void generateId() {
        if (this.id == null) {
            this.id = UUID.randomUUID().toString();
        }
    }
    
    /**
     * Méthode utilitaire pour ajouter une séance
     */
    public void ajouterSeance(Seance seance) {
        if (this.seances == null) {
            this.seances = new ArrayList<>();
        }
        seance.setEmploiDuTemps(this);
        this.seances.add(seance);
    }
    
    /**
     * Méthode utilitaire pour retirer une séance
     */
    public void retirerSeance(Seance seance) {
        if (this.seances != null) {
            this.seances.remove(seance);
            seance.setEmploiDuTemps(null);
        }
    }
    
    /**
     * Vérifie si l'emploi du temps est dans la période active
     */
    public boolean estDansPeriodeActive() {
        Date maintenant = new Date();
        return estActif && 
               (dateDebut == null || !maintenant.before(dateDebut)) &&
               (dateFin == null || !maintenant.after(dateFin));
    }
    
    /**
     * Retourne le nombre total de séances
     */
    public int getNombreSeances() {
        return seances != null ? seances.size() : 0;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        EmploiDuTemps that = (EmploiDuTemps) o;
        return Objects.equals(id, that.id) &&
                Objects.equals(nom, that.nom) &&
                Objects.equals(description, that.description) &&
                Objects.equals(dateDebut, that.dateDebut) &&
                Objects.equals(dateFin, that.dateFin) &&
                Objects.equals(estActif, that.estActif);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), id, nom, description, dateDebut, dateFin, estActif);
    }
}