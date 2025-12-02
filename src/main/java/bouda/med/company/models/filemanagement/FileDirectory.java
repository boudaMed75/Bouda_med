package bouda.med.company.models.filemanagement;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import bouda.med.company.models.audit.AuditableEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * Entity representing a directory in the project file structure.
 * Can be a root directory (meetings, modules) or a subdirectory.
 */
@Entity
@Table(name = "file_directories")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true, exclude = {"projetFileStructure", "parentDirectory", "subDirectories", "files"})
@ToString(exclude = {"projetFileStructure", "parentDirectory", "subDirectories", "files"})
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
    
    @Column(name = "taille_totale_bytes")
    @Builder.Default
    private Long tailleTotaleBytes = 0L;
    
    @Column(name = "nombre_total_fichiers")
    @Builder.Default
    private Integer nombreTotalFichiers = 0;
    
    @Column(name = "nombre_sous_dossiers")
    @Builder.Default
    private Integer nombreSousDossiers = 0;
    
    @Column(name = "est_actif", nullable = false)
    @Builder.Default
    private Boolean estActif = true;
    
    @Column(name = "est_protege", nullable = false)
    @Builder.Default
    private Boolean estProtege = false;
    
    @Column(name = "derniere_modification")
    @Temporal(TemporalType.TIMESTAMP)
    private Date derniereModification;
    
    // Relationship with ProjetFileStructure (Many-to-One)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "projet_file_structure_id", nullable = false)
    @JsonBackReference
    private ProjetFileStructure projetFileStructure;
    
    // Self-referencing relationship for subdirectories
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_directory_id")
    @JsonBackReference
    private FileDirectory parentDirectory;
    
    @OneToMany(mappedBy = "parentDirectory", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    @JsonManagedReference
    @Builder.Default
    private List<FileDirectory> subDirectories = new ArrayList<>();
    
    // Relationship with ProjectFile (One-to-Many)
    @OneToMany(mappedBy = "directory", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    @JsonManagedReference
    @Builder.Default
    private List<ProjectFile> files = new ArrayList<>();
    
    /**
     * Enum for directory types
     */
    public enum DirectoryType {
        MEETINGS("Réunions"),
        MODULES("Modules"),
        MODULE_SUBDIR("Sous-dossier de module"),
        CUSTOM("Personnalisé");
        
        private final String displayName;
        
        DirectoryType(String displayName) {
            this.displayName = displayName;
        }
        
        public String getDisplayName() {
            return displayName;
        }
    }
    
    /**
     * Adds a subdirectory.
     */
    public void addSubDirectory(FileDirectory subDirectory) {
        if (subDirectories == null) {
            subDirectories = new ArrayList<>();
        }
        subDirectories.add(subDirectory);
        subDirectory.setParentDirectory(this);
        subDirectory.setNiveauProfondeur(this.niveauProfondeur + 1);
        subDirectory.setCheminComplet(this.cheminComplet + "/" + subDirectory.getNom());
        updateStatistics();
    }
    
    /**
     * Removes a subdirectory.
     */
    public void removeSubDirectory(FileDirectory subDirectory) {
        if (subDirectories != null) {
            subDirectories.remove(subDirectory);
            subDirectory.setParentDirectory(null);
            updateStatistics();
        }
    }
    
    /**
     * Adds a file to the directory.
     */
    public void addFile(ProjectFile file) {
        if (files == null) {
            files = new ArrayList<>();
        }
        files.add(file);
        file.setDirectory(this);
        updateStatistics();
    }
    
    /**
     * Removes a file from the directory.
     */
    public void removeFile(ProjectFile file) {
        if (files != null) {
            files.remove(file);
            file.setDirectory(null);
            updateStatistics();
        }
    }
    
    /**
     * Updates directory statistics.
     */
    public void updateStatistics() {
        // Count files in this directory
        this.nombreTotalFichiers = files != null ? files.size() : 0;
        this.tailleTotaleBytes = files != null ? 
                files.stream().mapToLong(ProjectFile::getTailleFichierBytes).sum() : 0L;
        
        // Count subdirectories
        this.nombreSousDossiers = subDirectories != null ? subDirectories.size() : 0;
        
        // Add statistics from subdirectories
        if (subDirectories != null) {
            for (FileDirectory subDir : subDirectories) {
                subDir.updateStatistics();
                this.nombreTotalFichiers += subDir.getNombreTotalFichiers();
                this.tailleTotaleBytes += subDir.getTailleTotaleBytes();
            }
        }
        
        this.derniereModification = new Date();
    }
    
    /**
     * Gets the root directory.
     */
    public FileDirectory getRootDirectory() {
        FileDirectory current = this;
        while (current.getParentDirectory() != null) {
            current = current.getParentDirectory();
        }
        return current;
    }
    
    /**
     * Checks if this directory is a root directory.
     */
    public boolean isRootDirectory() {
        return parentDirectory == null;
    }
    
    /**
     * Gets the full path from root.
     */
    public String getFullPath() {
        if (parentDirectory == null) {
            return nom;
        }
        return parentDirectory.getFullPath() + "/" + nom;
    }
    
    /**
     * Gets all files recursively.
     */
    public List<ProjectFile> getAllFilesRecursively() {
        List<ProjectFile> allFiles = new ArrayList<>();
        if (files != null) {
            allFiles.addAll(files);
        }
        if (subDirectories != null) {
            for (FileDirectory subDir : subDirectories) {
                allFiles.addAll(subDir.getAllFilesRecursively());
            }
        }
        return allFiles;
    }
    
    /**
     * Finds a file by name.
     */
    public ProjectFile findFileByName(String fileName) {
        if (files != null) {
            return files.stream()
                    .filter(file -> fileName.equals(file.getNomFichier()))
                    .findFirst()
                    .orElse(null);
        }
        return null;
    }
    
    /**
     * Finds a subdirectory by name.
     */
    public FileDirectory findSubDirectoryByName(String dirName) {
        if (subDirectories != null) {
            return subDirectories.stream()
                    .filter(dir -> dirName.equals(dir.getNom()))
                    .findFirst()
                    .orElse(null);
        }
        return null;
    }
}