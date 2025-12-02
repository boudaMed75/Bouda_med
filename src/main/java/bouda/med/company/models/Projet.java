package bouda.med.company.models;

import java.util.Date;
import java.util.List;
import java.util.Objects;

import bouda.med.company.annotation.encryption.EncryptedField;
import bouda.med.company.models.listeners.EncryptionEntityListener;
import bouda.med.company.models.audit.AuditableEntity;
import bouda.med.company.models.filemanagement.ProjetFileStructure;
import bouda.med.company.user.User;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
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
@EqualsAndHashCode(callSuper = true, exclude = {"modules", "renions", "reunionLancement", "reunionCloture", "emploiDuTemps", "fileStructure", "chef"})
@ToString(exclude = {"modules", "renions", "reunionLancement", "reunionCloture", "emploiDuTemps", "fileStructure", "chef"})
public class Projet extends AuditableEntity {
    
    @Id
    private String projectID;
    
    @EncryptedField
    private String name;
    
    @EncryptedField
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @EncryptedField // Chiffrement de la date de début
    private Date start_date;
    
    @EncryptedField // Chiffrement de la date de fin
    private Date end_date;
    
    @EncryptedField // Chiffrement du statut actif/inactif
    @Column(name = "is_active")
    private boolean isActive;
    
    @EncryptedField // Chiffrement de la note
    private Double note;
    
    // Référence à l'utilisateur (ne pas chiffrer les relations)
    @ManyToOne
    @JoinColumn(name = "chef_pro")
    private User chef;
    
    // Collections (ne pas chiffrer les relations)
    @OneToMany(mappedBy = "projet", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<Modules> modules;
    
    @OneToMany(mappedBy = "projetRenion", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<Renion> renions;
    
    // Référence à la réunion de lancement
    @OneToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "reunion_lancement_id")
    private Renion reunionLancement;
    
    // Référence à la réunion de clôture
    @OneToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "reunion_cloture_id")
    private Renion reunionCloture;
    
    // Emploi du temps du projet
    @OneToOne(mappedBy = "projet", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private EmploiDuTemps emploiDuTemps;
    
    // Structure de fichiers du projet
    @OneToOne(mappedBy = "projet", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private ProjetFileStructure fileStructure;
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        Projet projet = (Projet) o;
        return isActive == projet.isActive &&
                Objects.equals(projectID, projet.projectID) &&
                Objects.equals(name, projet.name) &&
                Objects.equals(description, projet.description) &&
                Objects.equals(start_date, projet.start_date) &&
                Objects.equals(end_date, projet.end_date) &&
                Objects.equals(note, projet.note);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), projectID, name, description, start_date, end_date, isActive, note);
    }
}