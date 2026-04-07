package bouda.med.company.models;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnore;

import bouda.med.company.annotation.encryption.EncryptedField;
import bouda.med.company.models.audit.AuditableEntity;
import bouda.med.company.models.filemanagement.FileDirectory;
import bouda.med.company.models.listeners.EncryptionEntityListener;
import bouda.med.company.user.User;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@EntityListeners(EncryptionEntityListener.class)
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = true, exclude = { "encadrant", "projet", "parentModule", "sousModules", "demandeEns", "directory", "chapitres", "travauxDiriges", "travauxPratiques" })
@ToString(exclude = { "encadrant", "projet", "parentModule", "sousModules", "demandeEns", "directory", "chapitres", "travauxDiriges", "travauxPratiques" })
public class Modules extends AuditableEntity {

    @Id
    private String id;

    @EncryptedField
    private String name;

    @EncryptedField
    @Column(columnDefinition = "TEXT")
    private String description;

    @EncryptedField
    private Date start_date;

    @EncryptedField
    private Date end_date;

    private Boolean is_active;

    // Companion field for encryption of Boolean is_active
    @EncryptedField
    private String is_active_encrypted;

    @EncryptedField
    private Double note_mo;

    @EncryptedField
    private String code_module;

    @EncryptedField
    private String type;

    /** Indique si ce module est un sous-module (i.e. il a un parentModule) */
    private Boolean is_sub_module;

    /** Indique si ce module possède des sous-modules enfants */
    private Boolean has_sub_module;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User encadrant;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "project_id")
    private Projet projet;

    // --- RELATION RÉFLEXIVE ---

    /** Module parent (null si c'est un module racine) */
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_module_id")
    private Modules parentModule;

    /** Liste des sous-modules (modules enfants) */
    @OneToMany(mappedBy = "parentModule", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<Modules> sousModules;

    /** Chapitres directement associés à ce module (anciennement via SousModules) */
    @JsonIgnore
    @OneToMany(mappedBy = "module", fetch = FetchType.LAZY)
    private List<Chapitre> chapitres;

    /** Travaux Dirigés directement associés à ce module */
    @JsonIgnore
    @OneToMany(mappedBy = "module", fetch = FetchType.LAZY)
    private List<TravauxDiriges> travauxDiriges;

    /** Travaux Pratiques directement associés à ce module */
    @JsonIgnore
    @OneToMany(mappedBy = "module", fetch = FetchType.LAZY)
    private List<TravauxPratiques> travauxPratiques;

    @OneToMany(mappedBy = "demandedModel", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<DemandeEn> demandeEns;

    // --- GESTION DES FICHIERS ---
    @JsonIgnore
    @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JoinColumn(name = "directory_id")
    private FileDirectory directory;

    // --- LIFECYCLE ---

    @PrePersist
    public void prePersistOperations() {
        if (this.id == null) {
            this.id = UUID.randomUUID().toString();
        }
        // Déduire automatiquement is_sub_module
        if (this.is_sub_module == null) {
            this.is_sub_module = (this.parentModule != null);
        }
    }

    // --- LOGIQUE MÉTIER FICHIERS ---

    /**
     * Crée le dossier pour ce module et l'attache au dossier racine "Modules" du projet.
     */
    public void assignDirectory(FileDirectory modulesRootFolder) {
        if (this.directory == null && modulesRootFolder != null) {
            this.directory = FileDirectory.builder()
                    .nom(this.name)
                    .description("Espace de documents pour le module : " + this.name)
                    .type(FileDirectory.DirectoryType.MODULE)
                    .estProtege(true)
                    .estActif(true)
                    .projetFileStructure(modulesRootFolder.getProjetFileStructure())
                    .build();
            modulesRootFolder.addSubDirectory(this.directory);
        }
    }

    /**
     * Crée le dossier pour ce sous-module, rattaché au dossier du module parent.
     */
    public void createDirectoryForSubModule(FileDirectory parentModuleDirectory) {
        if (this.directory != null || parentModuleDirectory == null) {
            return;
        }
        this.directory = FileDirectory.builder()
                .nom(this.name)
                .description("Ressources du sous-module : " + this.name)
                .type(FileDirectory.DirectoryType.SUB_MODULE)
                .estProtege(false)
                .estActif(true)
                .projetFileStructure(parentModuleDirectory.getProjetFileStructure())
                .build();
        parentModuleDirectory.addSubDirectory(this.directory);
    }

    // --- MÉTHODES UTILITAIRES ---

    public boolean isCurrentlyActive() {
        if (is_active == null || !is_active) {
            return false;
        }
        Date now = new Date();
        return now.after(start_date) && now.before(end_date);
    }

    public long getDurationInDays() {
        if (start_date == null || end_date == null) {
            return 0;
        }
        long diff = end_date.getTime() - start_date.getTime();
        return diff / (1000 * 60 * 60 * 24);
    }

    public LocalDateTime getLastModifiedDate() {
        return this.getModifiedDate();
    }

    public String getLastModifiedBy() {
        return this.getModifiedBy();
    }

    public static class ModulesBuilder {
        public ModulesBuilder active(boolean isActive) {
            this.is_active = isActive;
            return this;
        }
    }
}