package bouda.med.company.models.filemanagement;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import bouda.med.company.models.Projet;
import bouda.med.company.models.audit.AuditableEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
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
 * Entity representing the file structure of a project.
 * Each project has one file structure containing directories for meetings and modules.
 */
@Entity
@Table(name = "projet_file_structures")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true, exclude = {"projet", "directories"})
@ToString(exclude = {"projet", "directories"})
public class ProjetFileStructure extends AuditableEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private String id;
    
    @Column(name = "nom", nullable = false, length = 255)
    private String nom;
    
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "structure_version", nullable = false)
    @Builder.Default
    private Integer structureVersion = 1;
    
    @Column(name = "taille_totale_bytes")
    @Builder.Default
    private Long tailleTotaleBytes = 0L;
    
    @Column(name = "nombre_total_fichiers")
    @Builder.Default
    private Integer nombreTotalFichiers = 0;
    
    @Column(name = "est_actif", nullable = false)
    @Builder.Default
    private Boolean estActif = true;
    
    @Column(name = "encryption_enabled", nullable = false)
    @Builder.Default
    private Boolean encryptionEnabled = true;
    
    @Column(name = "compression_enabled", nullable = false)
    @Builder.Default
    private Boolean compressionEnabled = true;
    
    @Column(name = "derniere_synchronisation")
    @Temporal(TemporalType.TIMESTAMP)
    private Date derniereSynchronisation;
    
    // Relationship with Projet (One-to-One)
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "projet_id", nullable = false, unique = true)
    @JsonBackReference
    private Projet projet;
    
    // Relationship with FileDirectory (One-to-Many)
    @OneToMany(mappedBy = "projetFileStructure", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    @JsonManagedReference
    @Builder.Default
    private List<FileDirectory> directories = new ArrayList<>();
    
    /**
     * Gets the meetings directory.
     */
    public FileDirectory getMeetingsDirectory() {
        return directories.stream()
                .filter(dir -> FileDirectory.DirectoryType.MEETINGS.equals(dir.getType()))
                .findFirst()
                .orElse(null);
    }
    
    /**
     * Gets the modules directory.
     */
    public FileDirectory getModulesDirectory() {
        return directories.stream()
                .filter(dir -> FileDirectory.DirectoryType.MODULES.equals(dir.getType()))
                .findFirst()
                .orElse(null);
    }
    
    /**
     * Adds a directory to the structure.
     */
    public void addDirectory(FileDirectory directory) {
        if (directories == null) {
            directories = new ArrayList<>();
        }
        directories.add(directory);
        directory.setProjetFileStructure(this);
    }
    
    /**
     * Removes a directory from the structure.
     */
    public void removeDirectory(FileDirectory directory) {
        if (directories != null) {
            directories.remove(directory);
            directory.setProjetFileStructure(null);
        }
    }
    
    /**
     * Updates the total size and file count.
     */
    public void updateStatistics() {
        if (directories != null) {
            this.tailleTotaleBytes = directories.stream()
                    .mapToLong(FileDirectory::getTailleTotaleBytes)
                    .sum();
            this.nombreTotalFichiers = directories.stream()
                    .mapToInt(FileDirectory::getNombreTotalFichiers)
                    .sum();
        }
        this.derniereSynchronisation = new Date();
    }
    
    /**
     * Gets the project ID for convenience.
     */
    public String getProjetId() {
        return projet != null ? projet.getProjectID() : null;
    }
    
    /**
     * Gets the project name for convenience.
     */
    public String getProjetNom() {
        return projet != null ? projet.getName() : null;
    }
}