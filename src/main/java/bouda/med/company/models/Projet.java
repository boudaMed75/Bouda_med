package bouda.med.company.models;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

import bouda.med.company.annotation.encryption.EncryptedField;
import bouda.med.company.models.audit.AuditableEntity;
import bouda.med.company.models.filemanagement.ProjetFileStructure;
import bouda.med.company.models.listeners.EncryptionEntityListener;
import bouda.med.company.user.User;
import jakarta.persistence.*;
import lombok.*;

@Entity
@EntityListeners(EncryptionEntityListener.class)
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
// Exclusion des listes pour éviter les boucles infinies (StackOverflowError)
@EqualsAndHashCode(callSuper = true, exclude = {
    "modules", 
    "renions", 
    "reunionLancement", 
    "reunionCloture", 
    "emploisDuTemps", 
    "periodesExamen",
    "periodesPreparation",
    "fileStructure", 
    "chef"
})
@ToString(exclude = {
    "modules", 
    "renions", 
    "reunionLancement", 
    "reunionCloture", 
    "emploisDuTemps", 
    "periodesExamen",
    "periodesPreparation",
    "fileStructure", 
    "chef"
})
public class Projet extends AuditableEntity {
    
    // --- IDENTIFICATION ---
    @Id
    private String projectID;
    
    @EncryptedField
    private String name;
    
    @EncryptedField
    @Column(columnDefinition = "TEXT")
    private String description;
    
    // --- DATES GLOBALES DU PROJET (SEMESTRE) ---
    @EncryptedField 
    private Date start_date; 
    
    @EncryptedField 
    private Date end_date;
    
    @EncryptedField 
    @Column(name = "is_active")
    private boolean isActive;
    
    @EncryptedField 
    private Double note;
    
    // --- ACTEURS ---
    @ManyToOne
    @JoinColumn(name = "chef_pro")
    private User chef;
    
    // --- CONTENU PEDAGOGIQUE ---
    @OneToMany(mappedBy = "projet", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<Modules> modules;
    
    // --- GESTION DES REUNIONS (LISTE) ---
    @OneToMany(mappedBy = "projetRenion", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<Renion> renions;
    
    // --- GESTION DES REUNIONS SPECIFIQUES (Lancement & Cloture) ---
    
    // MODIFICATION ICI : Passage en CascadeType.ALL + orphanRemoval = true
    // Cela garantit que si on supprime le Projet, cette réunion spécifique part avec.
    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "reunion_lancement_id")
    private Renion reunionLancement;
    
    // MODIFICATION ICI : Idem pour la clôture
    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "reunion_cloture_id")
    private Renion reunionCloture;
    
    // --- GESTION DU TEMPS (PLANNING & CALENDRIER) ---

    @OneToMany(mappedBy = "projet", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    private List<EmploiDuTemps> emploisDuTemps = new ArrayList<>();

    @OneToMany(mappedBy = "projet", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    private List<PeriodeExamen> periodesExamen = new ArrayList<>();

    @OneToMany(mappedBy = "projet", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    private List<PeriodePreparation> periodesPreparation = new ArrayList<>();
    
    // --- GESTION DES FICHIERS ---
    @OneToOne(mappedBy = "projet", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private ProjetFileStructure fileStructure;
    
    // ========================================================================
    // METHODES UTILITAIRES
    // ========================================================================
    
    public void ajouterEmploiDuTemps(EmploiDuTemps edt) {
        if (this.emploisDuTemps == null) this.emploisDuTemps = new ArrayList<>();
        edt.setProjet(this);
        this.emploisDuTemps.add(edt);
    }
    
    public void retirerEmploiDuTemps(EmploiDuTemps edt) {
        if (this.emploisDuTemps != null) {
            this.emploisDuTemps.remove(edt);
            edt.setProjet(null);
        }
    }

    public void ajouterPeriodeExamen(PeriodeExamen periode) {
        if (this.periodesExamen == null) this.periodesExamen = new ArrayList<>();
        periode.setProjet(this);
        this.periodesExamen.add(periode);
    }

    public void retirerPeriodeExamen(PeriodeExamen periode) {
        if (this.periodesExamen != null) {
            this.periodesExamen.remove(periode);
            periode.setProjet(null);
        }
    }

    public void ajouterPeriodePreparation(PeriodePreparation periode) {
        if (this.periodesPreparation == null) this.periodesPreparation = new ArrayList<>();
        periode.setProjet(this);
        this.periodesPreparation.add(periode);
    }

    public void retirerPeriodePreparation(PeriodePreparation periode) {
        if (this.periodesPreparation != null) {
            this.periodesPreparation.remove(periode);
            periode.setProjet(null);
        }
    }

    // ========================================================================
    // EQUALS & HASHCODE
    // ========================================================================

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