package bouda.med.company.models.filemanagement;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import bouda.med.company.models.audit.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "file_directories")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
// Exclusion pour éviter les boucles infinies Lombok/Jackson
@EqualsAndHashCode(callSuper = true, exclude = { "projetFileStructure", "parentDirectory", "subDirectories" })
@ToString(exclude = { "projetFileStructure", "parentDirectory", "subDirectories" })
@JsonIgnoreProperties({ "hibernateLazyInitializer", "handler" })
public class FileDirectory extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private String id;

    @Column(name = "nom", nullable = false, length = 255)
    private String nom;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "chemin_complet", nullable = false, length = 1000)
    private String cheminComplet;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private DirectoryType type;

    @Column(name = "niveau_profondeur", nullable = false)
    @Builder.Default
    private Integer niveauProfondeur = 0;

    // --- STATISTIQUES (Gérées manuellement car pas de table ProjectFile) ---
    @Column(name = "taille_totale_bytes")
    @Builder.Default
    private Long tailleTotaleBytes = 0L;

    @Column(name = "nombre_total_fichiers")
    @Builder.Default
    private Integer nombreTotalFichiers = 0;

    @Column(name = "est_actif", nullable = false)
    @Builder.Default
    private Boolean estActif = true;

    @Column(name = "est_protege", nullable = false)
    @Builder.Default
    private Boolean estProtege = false;

    @Column(name = "derniere_modification")
    @Temporal(TemporalType.TIMESTAMP)
    private Date derniereModification;

    // --- GOOGLE DRIVE INTEGRATION ---
    @Column(name = "drive_id")
    private String driveId;

    @Column(name = "drive_url")
    private String driveUrl;

    // --- RELATIONS ---

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "projet_file_structure_id", nullable = false)
    @JsonBackReference
    private ProjetFileStructure projetFileStructure;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_directory_id")
    @JsonBackReference
    private FileDirectory parentDirectory;

    @OneToMany(mappedBy = "parentDirectory", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    @JsonManagedReference
    @Builder.Default
    private List<FileDirectory> subDirectories = new ArrayList<>();

    // -------------------------------------------------------------------
    // NOTE: La relation List<ProjectFile> files a été SUPPRIMÉE
    // Les fichiers sont stockés physiquement sur le disque.
    // -------------------------------------------------------------------

    public enum DirectoryType {
        ROOT("Racine"),
        MEETINGS("Réunions"),
        MODULES_ROOT("Modules (Racine)"),
        MODULE("Module"),
        SUB_MODULE("Sous-Module"),
        HR_ROOT("Gestion RH"),
        FINANCE_ROOT("Finance"),
        FINANCIAL_BALANCE("Bilans"),
        CUSTOM("Personnalisé"),

        COURS_ROOT("Cours (Racine)"),
        CHAPITRE("Chapitre"),
        TD_ROOT("Travaux Dirigés (Racine)"),
        TD("Travaux Dirigés"),
        TP_ROOT("Travaux Pratiques (Racine)"),
        TP("Travaux Pratiques");

        private final String displayName;

        DirectoryType(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    // ========================================================================
    // MÉTHODES MÉTIER NÉCESSAIRES
    // ========================================================================

    /**
     * 1. Ajoute un sous-dossier et configure automatiquement son chemin.
     */
    public void addSubDirectory(FileDirectory subDirectory) {
        if (subDirectories == null)
            subDirectories = new ArrayList<>();

        subDirectory.setParentDirectory(this);
        subDirectory.setProjetFileStructure(this.projetFileStructure);

        // Calcul du niveau
        subDirectory.setNiveauProfondeur(this.niveauProfondeur + 1);

        // Calcul du chemin : /Parent/Enfant (gestion propre du slash racine)
        String parentPath = "/".equals(this.cheminComplet) ? "" : this.cheminComplet;
        subDirectory.setCheminComplet(parentPath + "/" + subDirectory.getNom());

        this.subDirectories.add(subDirectory);
        this.updateTimestamp();
    }

    /**
     * 2. Trouve un sous-dossier direct par son nom.
     * Essentiel pour que le Service puisse naviguer (ex: trouver "Java" dans
     * "Modules")
     */
    public FileDirectory findSubDirectoryByName(String dirName) {
        if (this.subDirectories == null)
            return null;

        return this.subDirectories.stream()
                .filter(d -> d.getNom().equals(dirName))
                .findFirst()
                .orElse(null);
    }

    /**
     * 3. Met à jour les statistiques (Taille et Nombre).
     * 
     * @param sizeChange  Taille à ajouter (positif) ou retirer (négatif)
     * @param countChange Nombre de fichiers à ajouter (+1) ou retirer (-1)
     */
    public void updateStats(long sizeChange, int countChange) {
        this.tailleTotaleBytes = (this.tailleTotaleBytes == null ? 0 : this.tailleTotaleBytes) + sizeChange;
        this.nombreTotalFichiers = (this.nombreTotalFichiers == null ? 0 : this.nombreTotalFichiers) + countChange;

        // Sécurité anti-négatif
        if (this.tailleTotaleBytes < 0)
            this.tailleTotaleBytes = 0L;
        if (this.nombreTotalFichiers < 0)
            this.nombreTotalFichiers = 0;

        this.updateTimestamp();

        // Optionnel : Propager la mise à jour au dossier parent (Récursivité vers le
        // haut)
        // Cela permet que le dossier "Modules" reflète la taille de "Java" + "Python"
        if (this.parentDirectory != null) {
            this.parentDirectory.updateStats(sizeChange, countChange);
        }
    }

    public void updateTimestamp() {
        this.derniereModification = new Date();
    }
}