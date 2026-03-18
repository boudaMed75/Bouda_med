package bouda.med.company.models;

import java.util.Date;
import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnore;

import bouda.med.company.annotation.encryption.EncryptedField;
import bouda.med.company.models.audit.AuditableEntity;
import bouda.med.company.models.filemanagement.FileDirectory; // Import nécessaire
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
import jakarta.persistence.OneToOne; // Import nécessaire
import jakarta.persistence.PrePersist;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@EntityListeners(EncryptionEntityListener.class)
// Exclusion des relations pour éviter les erreurs StackOverflow
@EqualsAndHashCode(callSuper = true, exclude = { "module", "chapitres", "directory" })
@ToString(exclude = { "module", "chapitres", "directory" })
public class SousModules extends AuditableEntity {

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

    private Boolean active;

    // Companion field for encryption of Boolean active
    @EncryptedField
    private String active_encrypted;

    private Double note_sous_module;

    // Companion field for encryption of Double note_sous_module
    @EncryptedField
    private String note_sous_module_encrypted;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "module_id")
    private Modules module;

    @OneToMany(mappedBy = "sousModules", cascade = CascadeType.ALL)
    private List<Chapitre> chapitres;

    @OneToMany(mappedBy = "sousModules", cascade = CascadeType.ALL)
    private List<TravauxDiriges> travauxDiriges;

    @OneToMany(mappedBy = "sousModules", cascade = CascadeType.ALL)
    private List<TravauxPratiques> travauxPratiques;

    // --- NOUVEAU : GESTION DES FICHIERS ---

    // Chaque sous-module possède son propre dossier pour stocker ses fichiers
    // (cours, TP, etc.)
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

        // Valider les dates par rapport au module parent
        // validateDates();
    }

    // --- LOGIQUE MÉTIER ---

    /**
     * Crée le dossier physique et logique pour ce sous-module.
     * Cette méthode doit être appelée par le Service lors de la création du
     * sous-module.
     * * @param parentModuleDirectory Le dossier du Module parent (ex:
     * "/Modules/Java")
     */
    public void createDirectoryForSubModule(FileDirectory parentModuleDirectory) {
        // Sécurité : Si le dossier existe déjà ou si le parent est null, on arrête
        if (this.directory != null || parentModuleDirectory == null) {
            return;
        }

        // 1. Création de l'objet Directory
        this.directory = FileDirectory.builder()
                .nom(this.name) // Le dossier prend le nom du sous-module (ex: "Introduction")
                .description("Ressources du sous-module : " + this.name)
                .type(FileDirectory.DirectoryType.SUB_MODULE)
                .estProtege(false) // On peut supprimer un sous-module
                .estActif(true)
                // On récupère la structure globale depuis le parent
                .projetFileStructure(parentModuleDirectory.getProjetFileStructure())
                .build();

        // 2. Attachement au dossier parent (Mise à jour du chemin complet
        // "/Modules/Java/Introduction")
        parentModuleDirectory.addSubDirectory(this.directory);
    }

    // --- METHODES UTILITAIRES EXISTANTES ---

    // Méthode utilitaire pour vérifier si le sous-module est actif en fonction des
    // dates
    public boolean isCurrentlyActive() {
        if (active == null || !active) {
            return false;
        }

        Date now = new Date();
        return now.after(start_date) && now.before(end_date);
    }

    // Méthode pour calculer la durée du sous-module en jours
    public long getDurationInDays() {
        if (start_date == null || end_date == null) {
            return 0;
        }

        long diff = end_date.getTime() - start_date.getTime();
        return diff / (1000 * 60 * 60 * 24); // Conversion en jours
    }
}