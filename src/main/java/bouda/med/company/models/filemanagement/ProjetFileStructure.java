package bouda.med.company.models.filemanagement;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import bouda.med.company.models.Projet;
import bouda.med.company.models.audit.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "projet_file_structures")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true, exclude = { "projet", "rootDirectory" })
@ToString(exclude = { "projet", "rootDirectory" })
public class ProjetFileStructure extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private String id;

    @Column(name = "nom", nullable = false)
    private String nom;

    @Column(name = "est_actif")
    @Builder.Default
    private Boolean estActif = true;

    // Lien vers le Projet (Parent)
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "projet_id", nullable = false, unique = true)
    @JsonBackReference
    private Projet projet;

    // Lien vers la Racine unique (Le dossier "/")
    @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    @JoinColumn(name = "root_directory_id")
    @JsonManagedReference
    private FileDirectory rootDirectory;

    /**
     * Initialise l'arborescence standard :
     * 1. Racine
     * 2. Réunions
     * 3. Modules
     * 4. Gestion RH
     * 5. Finance -> Bilans Financiers
     */
    public void initializeStandardTree() {
        // 1. Création Racine "/"
        this.rootDirectory = FileDirectory.builder()
                .nom("Racine")
                .cheminComplet("/")
                .type(FileDirectory.DirectoryType.ROOT)
                .niveauProfondeur(0)
                .estProtege(true)
                .projetFileStructure(this)
                .build();

        // 2. Dossier Réunions
        FileDirectory reunionsDir = createSystemDirectory(rootDirectory, "Réunions",
                FileDirectory.DirectoryType.MEETINGS, "PVs de réunions");

        // 2.1 Sous-dossiers par type de réunion
        for (bouda.med.company.models.Renion.TypeReunion type : bouda.med.company.models.Renion.TypeReunion.values()) {
            createSystemDirectory(reunionsDir, type.name(), FileDirectory.DirectoryType.MEETINGS,
                    "Réunions de type " + type.name());
        }

        // 3. Dossier Modules (Conteneur global)
        createSystemDirectory(rootDirectory, "Modules", FileDirectory.DirectoryType.MODULES_ROOT, "Espace pédagogique");

        // 4. Dossier RH
        createSystemDirectory(rootDirectory, "Gestion RH", FileDirectory.DirectoryType.HR_ROOT, "Contrats et infos RH");

        // 5. Dossier Finance
        FileDirectory financeDir = createSystemDirectory(rootDirectory, "Finance",
                FileDirectory.DirectoryType.FINANCE_ROOT, "Gestion financière");

        // 5.1 Sous-dossier Bilans (dans Finance)
        createSystemDirectory(financeDir, "Bilans Financiers", FileDirectory.DirectoryType.FINANCIAL_BALANCE,
                "Bilans annuels et mensuels");
    }

    // Helper pour créer un dossier proprement
    private FileDirectory createSystemDirectory(FileDirectory parent, String name, FileDirectory.DirectoryType type,
            String desc) {
        FileDirectory dir = FileDirectory.builder()
                .nom(name)
                .description(desc)
                .type(type)
                .estProtege(true) // On protège les dossiers systèmes
                .projetFileStructure(this)
                .build();

        // L'ajout via cette méthode gère automatiquement le chemin et le parent
        parent.addSubDirectory(dir);
        return dir;
    }

    // --- Helpers pour récupérer les dossiers clés rapidement ---

    public FileDirectory getModulesRootDirectory() {
        return findDirectoryByType(rootDirectory, FileDirectory.DirectoryType.MODULES_ROOT);
    }

    // Algorithme de recherche simple (DFS)
    private FileDirectory findDirectoryByType(FileDirectory node, FileDirectory.DirectoryType type) {
        if (node == null)
            return null;
        if (node.getType() == type)
            return node;

        if (node.getSubDirectories() != null) {
            for (FileDirectory child : node.getSubDirectories()) {
                FileDirectory res = findDirectoryByType(child, type);
                if (res != null)
                    return res;
            }
        }
        return null;
    }
}