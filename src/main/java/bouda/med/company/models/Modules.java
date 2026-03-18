package bouda.med.company.models;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnore;

import bouda.med.company.annotation.encryption.EncryptedField;
import bouda.med.company.models.audit.AuditableEntity;
import bouda.med.company.models.filemanagement.FileDirectory; // IMPORT NÉCESSAIRE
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
import jakarta.persistence.OneToOne; // IMPORT NÉCESSAIRE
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
// AJOUT DE "directory" DANS LES EXCLUSIONS
@EqualsAndHashCode(callSuper = true, exclude = { "encadrant", "projet", "sousModules", "demandeEns", "directory" })
@ToString(exclude = { "encadrant", "projet", "sousModules", "demandeEns", "directory" })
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

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User encadrant;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "project_id")
    private Projet projet;

    @OneToMany(mappedBy = "module", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<SousModules> sousModules;

    @OneToMany(mappedBy = "demandedModel", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<DemandeEn> demandeEns;

    // --- NOUVEAU : GESTION DES FICHIERS ---
    // Ce dossier contiendra les fichiers du module et les dossiers des sous-modules
    @JsonIgnore
    @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JoinColumn(name = "directory_id")
    private FileDirectory directory;

    // --- LIFECYCLE ---

    @PrePersist
    public void prePersistOperations() {
        // Générer l'ID si nécessaire
        if (this.id == null) {
            this.id = UUID.randomUUID().toString();
        }
        // validateDates();
    }

    // --- NOUVELLE LOGIQUE MÉTIER POUR LES FICHIERS ---

    /**
     * Crée le dossier pour ce module et l'attache au dossier racine "Modules" du
     * projet.
     * Cette méthode doit être appelée par le Service lors de la création du Module.
     * * @param modulesRootFolder Le dossier parent (ex: "/Modules") récupéré depuis
     * ProjetFileStructure
     */
    public void assignDirectory(FileDirectory modulesRootFolder) {
        // On ne crée le dossier que s'il n'existe pas encore et si on a un parent
        // valide
        if (this.directory == null && modulesRootFolder != null) {

            // Création de l'objet Directory
            this.directory = FileDirectory.builder()
                    .nom(this.name) // Le nom du dossier sera le nom du module (ex: "Java Avancé")
                    .description("Espace de documents pour le module : " + this.name)
                    .type(FileDirectory.DirectoryType.MODULE) // Type spécifique MODULE
                    .estProtege(true) // On protège le dossier pour ne pas le supprimer par erreur
                    .estActif(true)
                    // On lie à la structure globale via le parent
                    .projetFileStructure(modulesRootFolder.getProjetFileStructure())
                    .build();

            // On attache physiquement ce dossier au dossier racine "Modules"
            // Cela va mettre à jour le chemin complet (ex: "/Modules/Java Avancé")
            modulesRootFolder.addSubDirectory(this.directory);
        }
    }

    // --- METHODES UTILITAIRES EXISTANTES ---

    // Méthode utilitaire pour vérifier si le module est actif en fonction des dates
    public boolean isCurrentlyActive() {
        if (is_active == null || !is_active) {
            return false;
        }

        Date now = new Date();
        return now.after(start_date) && now.before(end_date);
    }

    // Méthode pour calculer la durée du module en jours
    public long getDurationInDays() {
        if (start_date == null || end_date == null) {
            return 0;
        }

        long diff = end_date.getTime() - start_date.getTime();
        return diff / (1000 * 60 * 60 * 24); // Conversion en jours
    }

    // Add missing getter methods for audit fields (using Lombok-generated getters)
    public LocalDateTime getLastModifiedDate() {
        return this.getModifiedDate(); // Use Lombok-generated getter
    }

    public String getLastModifiedBy() {
        return this.getModifiedBy(); // Use Lombok-generated getter
    }

    // Add custom builder method for is_active field
    public static class ModulesBuilder {
        public ModulesBuilder active(boolean isActive) {
            this.is_active = isActive;
            return this;
        }
    }
}