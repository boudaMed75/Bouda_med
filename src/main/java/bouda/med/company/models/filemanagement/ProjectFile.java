package bouda.med.company.models.filemanagement;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonBackReference;

import bouda.med.company.models.Modules;
import bouda.med.company.models.audit.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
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
 * Entity representing a file in the project structure.
 * Files are encrypted and compressed for security and optimization.
 */
@Entity
@Table(name = "project_files")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true, exclude = {"directory", "module", "contenuCrypte"})
@ToString(exclude = {"directory", "module", "contenuCrypte"})
public class ProjectFile extends AuditableEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private String id;
    
    @Column(name = "nom_fichier", nullable = false, length = 255)
    private String nomFichier;
    
    @Column(name = "nom_fichier_original", nullable = false, length = 255)
    private String nomFichierOriginal;
    
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "extension", length = 10)
    private String extension;
    
    @Column(name = "type_mime", length = 100)
    private String typeMime;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "type_fichier", nullable = false)
    private FileType typeFichier;
    
    @Column(name = "taille_fichier_bytes", nullable = false)
    private Long tailleFichierBytes;
    
    @Column(name = "taille_originale_bytes", nullable = false)
    private Long tailleOriginaleBytes;
    
    @Column(name = "checksum_md5", length = 32)
    private String checksumMd5;
    
    @Column(name = "checksum_sha256", length = 64)
    private String checksumSha256;
    
    @Column(name = "est_crypte", nullable = false)
    @Builder.Default
    private Boolean estCrypte = true;
    
    @Column(name = "est_compresse", nullable = false)
    @Builder.Default
    private Boolean estCompresse = true;
    
    @Column(name = "algorithme_cryptage", length = 50)
    @Builder.Default
    private String algorithmeCryptage = "AES-256-GCM";
    
    @Column(name = "algorithme_compression", length = 50)
    @Builder.Default
    private String algorithmeCompression = "GZIP";
    
    @Column(name = "vecteur_initialisation", length = 500)
    private String vecteurInitialisation;
    
    @Column(name = "ratio_compression")
    private Double ratioCompression;
    
    @Column(name = "version_fichier", nullable = false)
    @Builder.Default
    private Integer versionFichier = 1;
    
    @Column(name = "est_actif", nullable = false)
    @Builder.Default
    private Boolean estActif = true;
    
    @Column(name = "est_lecture_seule", nullable = false)
    @Builder.Default
    private Boolean estLectureSeule = false;
    
    @Column(name = "date_derniere_modification")
    @Temporal(TemporalType.TIMESTAMP)
    private Date dateDerniereModification;
    
    @Column(name = "date_dernier_acces")
    @Temporal(TemporalType.TIMESTAMP)
    private Date dateDernierAcces;
    
    @Column(name = "chemin_stockage_physique", length = 1000)
    private String cheminStockagePhysique;
    
    @Column(name = "metadata_json", columnDefinition = "TEXT")
    private String metadataJson;
    
    // Encrypted and compressed file content
    @Lob
    @Column(name = "contenu_crypte")
    private byte[] contenuCrypte;
    
    // Relationship with FileDirectory (Many-to-One)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "directory_id", nullable = false)
    @JsonBackReference
    private FileDirectory directory;
    
    // Relationship with Modules (Many-to-One) - optional, for module-related files
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "module_id")
    private Modules module;
    
    /**
     * Enum for file types
     */
    public enum FileType {
        DOCUMENT("Document"),
        IMAGE("Image"),
        VIDEO("Vidéo"),
        AUDIO("Audio"),
        ARCHIVE("Archive"),
        CODE("Code source"),
        PRESENTATION("Présentation"),
        SPREADSHEET("Tableur"),
        PDF("PDF"),
        TEXT("Texte"),
        MEETING_MINUTES("Procès-verbal de réunion"),
        MODULE_CONTENT("Contenu de module"),
        OTHER("Autre");
        
        private final String displayName;
        
        FileType(String displayName) {
            this.displayName = displayName;
        }
        
        public String getDisplayName() {
            return displayName;
        }
        
        /**
         * Determines file type from extension
         */
        public static FileType fromExtension(String extension) {
            if (extension == null) return OTHER;
            
            String ext = extension.toLowerCase();
            switch (ext) {
                case "pdf": return PDF;
                case "doc", "docx", "odt": return DOCUMENT;
                case "xls", "xlsx", "ods": return SPREADSHEET;
                case "ppt", "pptx", "odp": return PRESENTATION;
                case "txt", "md", "rtf": return TEXT;
                case "jpg", "jpeg", "png", "gif", "bmp", "svg": return IMAGE;
                case "mp4", "avi", "mkv", "mov", "wmv": return VIDEO;
                case "mp3", "wav", "flac", "aac": return AUDIO;
                case "zip", "rar", "7z", "tar", "gz": return ARCHIVE;
                case "java", "js", "py", "cpp", "c", "h", "cs", "php": return CODE;
                default: return OTHER;
            }
        }
    }
    
    /**
     * Gets the file extension from filename.
     */
    public static String extractExtension(String filename) {
        if (filename == null || filename.isEmpty()) return null;
        
        int lastDotIndex = filename.lastIndexOf('.');
        if (lastDotIndex == -1 || lastDotIndex == filename.length() - 1) {
            return null;
        }
        return filename.substring(lastDotIndex + 1).toLowerCase();
    }
    
    /**
     * Updates file modification date.
     */
    public void updateModificationDate() {
        this.dateDerniereModification = new Date();
    }
    
    /**
     * Updates file access date.
     */
    public void updateAccessDate() {
        this.dateDernierAcces = new Date();
    }
    
    /**
     * Calculates compression ratio.
     */
    public void calculateCompressionRatio() {
        if (tailleOriginaleBytes != null && tailleFichierBytes != null && tailleOriginaleBytes > 0) {
            this.ratioCompression = (double) tailleFichierBytes / tailleOriginaleBytes;
        }
    }
    
    /**
     * Gets the directory path.
     */
    public String getDirectoryPath() {
        return directory != null ? directory.getCheminComplet() : null;
    }
    
    /**
     * Gets the full file path.
     */
    public String getFullPath() {
        String dirPath = getDirectoryPath();
        return dirPath != null ? dirPath + "/" + nomFichier : nomFichier;
    }
    
    /**
     * Checks if file is encrypted.
     */
    public boolean isEncrypted() {
        return Boolean.TRUE.equals(estCrypte) && contenuCrypte != null;
    }
    
    /**
     * Checks if file is compressed.
     */
    public boolean isCompressed() {
        return Boolean.TRUE.equals(estCompresse);
    }
    
    /**
     * Gets human-readable file size.
     */
    public String getHumanReadableSize() {
        return formatFileSize(tailleFichierBytes);
    }
    
    /**
     * Gets human-readable original file size.
     */
    public String getHumanReadableOriginalSize() {
        return formatFileSize(tailleOriginaleBytes);
    }
    
    /**
     * Formats file size in human-readable format.
     */
    private static String formatFileSize(Long bytes) {
        if (bytes == null || bytes == 0) return "0 B";
        
        String[] units = {"B", "KB", "MB", "GB", "TB"};
        int unitIndex = 0;
        double size = bytes.doubleValue();
        
        while (size >= 1024 && unitIndex < units.length - 1) {
            size /= 1024;
            unitIndex++;
        }
        
        return String.format("%.2f %s", size, units[unitIndex]);
    }
    
    /**
     * Gets the project ID from directory structure.
     */
    public String getProjetId() {
        if (directory != null && directory.getProjetFileStructure() != null) {
            return directory.getProjetFileStructure().getProjet().getProjectID();
        }
        return null;
    }
    
    /**
     * Checks if file is a meeting file.
     */
    public boolean isMeetingFile() {
        return directory != null && 
               FileDirectory.DirectoryType.MEETINGS.equals(directory.getType());
    }
    
    /**
     * Checks if file is a module file.
     */
    public boolean isModuleFile() {
        return directory != null && 
               (FileDirectory.DirectoryType.MODULES_ROOT.equals(directory.getType()) ||
                FileDirectory.DirectoryType.SUB_MODULE.equals(directory.getType()));
    }
}