package bouda.med.company.DTO.filemanagement;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import bouda.med.company.models.filemanagement.ProjetFileStructure;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for project file structure responses.
 * Contains complete file structure information including directories and statistics.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjetFileStructureResponseDto {
    
    private String id;
    private String nom;
    private String description;
    private Integer structureVersion;
    
    // Statistics
    private Long tailleTotaleBytes;
    private String tailleTotaleFormatted;
    private Integer nombreTotalFichiers;
    
    // Settings
    private Boolean estActif;
    private Boolean encryptionEnabled;
    private Boolean compressionEnabled;
    
    // Dates
    private Date derniereSynchronisation;
    private Date dateCreation;
    private Date dateModification;
    
    // Project information
    private String projetId;
    private String projetNom;
    private String projetDescription;
    private String projetCategory;
    
    // Root directories
    private List<FileDirectoryResponseDto> directories;
    private FileDirectoryResponseDto meetingsDirectory;
    private FileDirectoryResponseDto modulesDirectory;
    
    // Advanced statistics
    private FileStructureStatistics statistics;
    
    /**
     * Creates a response DTO from a ProjetFileStructure entity.
     */
    public static ProjetFileStructureResponseDto fromEntity(ProjetFileStructure fileStructure) {
        return fromEntity(fileStructure, true, false);
    }
    
    /**
     * Creates a response DTO from a ProjetFileStructure entity with options.
     */
    public static ProjetFileStructureResponseDto fromEntity(ProjetFileStructure fileStructure, 
                                                          boolean includeDirectories, 
                                                          boolean includeFiles) {
        if (fileStructure == null) {
            return null;
        }
        
        ProjetFileStructureResponseDto.ProjetFileStructureResponseDtoBuilder builder = 
                ProjetFileStructureResponseDto.builder()
                .id(fileStructure.getId())
                .nom(fileStructure.getNom())
                .description(fileStructure.getDescription())
                .structureVersion(fileStructure.getStructureVersion())
                .tailleTotaleBytes(fileStructure.getTailleTotaleBytes())
                .tailleTotaleFormatted(formatFileSize(fileStructure.getTailleTotaleBytes()))
                .nombreTotalFichiers(fileStructure.getNombreTotalFichiers())
                .estActif(fileStructure.getEstActif())
                .encryptionEnabled(fileStructure.getEncryptionEnabled())
                .compressionEnabled(fileStructure.getCompressionEnabled())
                .derniereSynchronisation(fileStructure.getDerniereSynchronisation())
                .dateCreation(fileStructure.getCreatedDate() != null ? 
                        java.sql.Timestamp.valueOf(fileStructure.getCreatedDate()) : null)
                .dateModification(null)
                .projetId(fileStructure.getProjetId())
                .projetNom(fileStructure.getProjetNom());
        
        // Add project details if available
        if (fileStructure.getProjet() != null) {
            builder.projetDescription(fileStructure.getProjet().getDescription());
        }
        
        // Include directories if requested
        if (includeDirectories && fileStructure.getDirectories() != null) {
            List<FileDirectoryResponseDto> dirList = fileStructure.getDirectories().stream()
                    .map(dir -> FileDirectoryResponseDto.fromEntity(dir, true, includeFiles))
                    .collect(Collectors.toList());
            builder.directories(dirList);
            
            // Set specific directory references
            builder.meetingsDirectory(FileDirectoryResponseDto.fromEntity(
                    fileStructure.getMeetingsDirectory(), true, includeFiles))
                   .modulesDirectory(FileDirectoryResponseDto.fromEntity(
                    fileStructure.getModulesDirectory(), true, includeFiles));
        }
        
        // Calculate and add statistics
        FileStructureStatistics stats = calculateStatistics(fileStructure);
        builder.statistics(stats);
        
        return builder.build();
    }
    
    /**
     * Calculates comprehensive statistics for the file structure.
     */
    private static FileStructureStatistics calculateStatistics(ProjetFileStructure fileStructure) {
        return FileStructureStatistics.builder()
                .totalDirectories(fileStructure.getDirectories() != null ? fileStructure.getDirectories().size() : 0)
                .totalFiles(fileStructure.getNombreTotalFichiers() != null ? fileStructure.getNombreTotalFichiers() : 0)
                .totalSize(fileStructure.getTailleTotaleBytes() != null ? fileStructure.getTailleTotaleBytes() : 0L)
                .totalSizeFormatted(formatFileSize(fileStructure.getTailleTotaleBytes()))
                .encryptionRate(calculateEncryptionRate(fileStructure))
                .compressionRate(calculateCompressionRate(fileStructure))
                .lastSyncAge(calculateLastSyncAge(fileStructure.getDerniereSynchronisation()))
                .isHealthy(isStructureHealthy(fileStructure))
                .build();
    }
    
    /**
     * Calculates encryption rate (percentage of encrypted files).
     */
    private static double calculateEncryptionRate(ProjetFileStructure fileStructure) {
        // This would require analyzing all files in the structure
        // For now, return based on encryption setting
        return Boolean.TRUE.equals(fileStructure.getEncryptionEnabled()) ? 100.0 : 0.0;
    }
    
    /**
     * Calculates compression rate (percentage of compressed files).
     */
    private static double calculateCompressionRate(ProjetFileStructure fileStructure) {
        // This would require analyzing all files in the structure
        // For now, return based on compression setting
        return Boolean.TRUE.equals(fileStructure.getCompressionEnabled()) ? 100.0 : 0.0;
    }
    
    /**
     * Calculates days since last synchronization.
     */
    private static Long calculateLastSyncAge(Date lastSync) {
        if (lastSync == null) return null;
        
        long diffInMillis = System.currentTimeMillis() - lastSync.getTime();
        return diffInMillis / (24 * 60 * 60 * 1000); // Convert to days
    }
    
    /**
     * Determines if the file structure is healthy.
     */
    private static boolean isStructureHealthy(ProjetFileStructure fileStructure) {
        if (!Boolean.TRUE.equals(fileStructure.getEstActif())) {
            return false;
        }
        
        // Check if recently synchronized (within 30 days)
        Date lastSync = fileStructure.getDerniereSynchronisation();
        if (lastSync != null) {
            long daysSinceSync = calculateLastSyncAge(lastSync);
            if (daysSinceSync > 30) {
                return false;
            }
        }
        
        return true;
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
     * Gets the storage utilization as a percentage.
     */
    public double getStorageUtilization() {
        // Conceptual calculation - could be based on allocated vs used space
        if (tailleTotaleBytes == null || tailleTotaleBytes == 0) {
            return 0.0;
        }
        
        // Assume some maximum storage per project (configurable)
        long maxStorageBytes = 10L * 1024 * 1024 * 1024; // 10 GB
        return Math.min(100.0, (tailleTotaleBytes.doubleValue() / maxStorageBytes) * 100.0);
    }
    
    /**
     * Statistics sub-DTO.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FileStructureStatistics {
        private int totalDirectories;
        private int totalFiles;
        private long totalSize;
        private String totalSizeFormatted;
        private double encryptionRate;
        private double compressionRate;
        private Long lastSyncAge;
        private boolean isHealthy;
        
        /**
         * Gets health status as string.
         */
        public String getHealthStatus() {
            return isHealthy ? "Healthy" : "Needs Attention";
        }
        
        /**
         * Gets sync status description.
         */
        public String getSyncStatus() {
            if (lastSyncAge == null) {
                return "Never synchronized";
            } else if (lastSyncAge == 0) {
                return "Recently synchronized";
            } else if (lastSyncAge == 1) {
                return "1 day ago";
            } else {
                return lastSyncAge + " days ago";
            }
        }
    }
}