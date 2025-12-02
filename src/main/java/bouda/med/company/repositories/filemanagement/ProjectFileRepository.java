package bouda.med.company.repositories.filemanagement;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import bouda.med.company.models.filemanagement.ProjectFile;

/**
 * Repository interface for ProjectFile entity operations.
 * Handles database operations for individual files within the project structure.
 */
@Repository
public interface ProjectFileRepository extends JpaRepository<ProjectFile, String> {
    
    /**
     * Finds files by directory ID.
     * 
     * @param directoryId The directory ID
     * @return List of files in the directory
     */
    List<ProjectFile> findByDirectoryId(String directoryId);
    
    /**
     * Finds files by project ID through the directory structure relationship.
     * 
     * @param projetId The project ID
     * @return List of files in the project ordered by modification date
     */
    @Query("SELECT pf FROM ProjectFile pf WHERE pf.directory.projetFileStructure.projet.projectID = :projetId " +
           "ORDER BY pf.dateDerniereModification DESC")
    List<ProjectFile> findByProjetIdOrderByDateDerniereModificationDesc(@Param("projetId") String projetId);
    
    /**
     * Finds active files by directory ID.
     * 
     * @param directoryId The directory ID
     * @return List of active files in the directory
     */
    List<ProjectFile> findByDirectoryIdAndEstActifTrue(String directoryId);
    
    /**
     * Finds files by file type.
     * 
     * @param typeFichier The file type
     * @return List of files of the specified type
     */
    List<ProjectFile> findByTypeFichier(ProjectFile.FileType typeFichier);
    
    /**
     * Finds files by module ID.
     * 
     * @param moduleId The module ID
     * @return List of files associated with the module
     */
    List<ProjectFile> findByModuleId(String moduleId);
    
    /**
     * Finds files by name containing the specified text (case-insensitive).
     * 
     * @param nomFichier The text to search for in the filename
     * @return List of matching files
     */
    @Query("SELECT pf FROM ProjectFile pf WHERE LOWER(pf.nomFichier) LIKE LOWER(CONCAT('%', :nomFichier, '%'))")
    List<ProjectFile> findByNomFichierContainingIgnoreCase(@Param("nomFichier") String nomFichier);
    
    /**
     * Finds files by extension.
     * 
     * @param extension The file extension
     * @return List of files with the specified extension
     */
    List<ProjectFile> findByExtension(String extension);
    
    /**
     * Finds encrypted files.
     * 
     * @return List of encrypted files
     */
    List<ProjectFile> findByEstCrypteTrue();
    
    /**
     * Finds compressed files.
     * 
     * @return List of compressed files
     */
    List<ProjectFile> findByEstCompresseTrue();
    
    /**
     * Finds read-only files.
     * 
     * @return List of read-only files
     */
    List<ProjectFile> findByEstLectureSeuleTrue();
    
    /**
     * Finds files with size above the specified threshold.
     * 
     * @param sizeThreshold The size threshold in bytes
     * @return List of large files
     */
    @Query("SELECT pf FROM ProjectFile pf WHERE pf.tailleFichierBytes > :sizeThreshold")
    List<ProjectFile> findLargeFiles(@Param("sizeThreshold") Long sizeThreshold);
    
    /**
     * Finds files modified within the specified date range.
     * 
     * @param startDate Start date
     * @param endDate End date
     * @return List of files modified within the date range
     */
    List<ProjectFile> findByDateDerniereModificationBetween(Date startDate, Date endDate);
    
    /**
     * Finds files by checksum (for duplicate detection).
     * 
     * @param checksumSha256 The SHA-256 checksum
     * @return List of files with the same checksum
     */
    List<ProjectFile> findByChecksumSha256(String checksumSha256);
    
    /**
     * Finds duplicate files based on SHA-256 checksum.
     * 
     * @return List of files that have duplicates
     */
    @Query("SELECT pf FROM ProjectFile pf WHERE pf.checksumSha256 IN " +
           "(SELECT pf2.checksumSha256 FROM ProjectFile pf2 GROUP BY pf2.checksumSha256 HAVING COUNT(pf2) > 1)")
    List<ProjectFile> findDuplicateFiles();
    
    /**
     * Finds files by MIME type.
     * 
     * @param typeMime The MIME type
     * @return List of files with the specified MIME type
     */
    List<ProjectFile> findByTypeMime(String typeMime);
    
    /**
     * Finds files by compression algorithm.
     * 
     * @param algorithmeCompression The compression algorithm
     * @return List of files using the specified compression algorithm
     */
    List<ProjectFile> findByAlgorithmeCompression(String algorithmeCompression);
    
    /**
     * Finds files by encryption algorithm.
     * 
     * @param algorithmeCryptage The encryption algorithm
     * @return List of files using the specified encryption algorithm
     */
    List<ProjectFile> findByAlgorithmeCryptage(String algorithmeCryptage);
    
    /**
     * Gets the total storage size for a project.
     * 
     * @param projetId The project ID
     * @return Total storage size in bytes
     */
    @Query("SELECT COALESCE(SUM(pf.tailleFichierBytes), 0) FROM ProjectFile pf " +
           "WHERE pf.directory.projetFileStructure.projet.projectID = :projetId")
    Long getTotalStorageSizeByProject(@Param("projetId") String projetId);
    
    /**
     * Gets the total number of files for a project.
     * 
     * @param projetId The project ID
     * @return Total number of files
     */
    @Query("SELECT COUNT(pf) FROM ProjectFile pf " +
           "WHERE pf.directory.projetFileStructure.projet.projectID = :projetId")
    Long getTotalFileCountByProject(@Param("projetId") String projetId);
    
    /**
     * Gets file statistics by type for a project.
     * 
     * @param projetId The project ID
     * @return List of statistics grouped by file type
     */
    @Query("SELECT pf.typeFichier, COUNT(pf), COALESCE(SUM(pf.tailleFichierBytes), 0) " +
           "FROM ProjectFile pf WHERE pf.directory.projetFileStructure.projet.projectID = :projetId " +
           "GROUP BY pf.typeFichier")
    List<Object[]> getFileStatisticsByTypeAndProject(@Param("projetId") String projetId);
    
    /**
     * Gets compression statistics for a project.
     * 
     * @param projetId The project ID
     * @return Compression statistics [total_files, compressed_files, avg_compression_ratio]
     */
    @Query("SELECT COUNT(pf), SUM(CASE WHEN pf.estCompresse = true THEN 1 ELSE 0 END), " +
           "AVG(CASE WHEN pf.estCompresse = true THEN pf.ratioCompression ELSE NULL END) " +
           "FROM ProjectFile pf WHERE pf.directory.projetFileStructure.projet.projectID = :projetId")
    Object[] getCompressionStatsByProject(@Param("projetId") String projetId);
    
    /**
     * Finds orphaned files (files without a valid directory).
     * 
     * @return List of orphaned files
     */
    @Query("SELECT pf FROM ProjectFile pf WHERE pf.directory IS NULL")
    List<ProjectFile> findOrphanedFiles();
    
    /**
     * Finds files with specific version.
     * 
     * @param versionFichier The file version
     * @return List of files with the specified version
     */
    List<ProjectFile> findByVersionFichier(Integer versionFichier);
    
    /**
     * Finds files with high compression ratio (well compressed).
     * 
     * @param ratioThreshold The compression ratio threshold (e.g., 0.5 for 50% compression)
     * @return List of well-compressed files
     */
    @Query("SELECT pf FROM ProjectFile pf WHERE pf.ratioCompression < :ratioThreshold AND pf.estCompresse = true")
    List<ProjectFile> findWellCompressedFiles(@Param("ratioThreshold") Double ratioThreshold);
    
    /**
     * Finds files by directory type (meetings, modules, etc.).
     * 
     * @param directoryType The directory type
     * @return List of files in directories of the specified type
     */
    @Query("SELECT pf FROM ProjectFile pf WHERE pf.directory.type = :directoryType")
    List<ProjectFile> findByDirectoryType(@Param("directoryType") bouda.med.company.models.filemanagement.FileDirectory.DirectoryType directoryType);
    
    /**
     * Finds the most recently modified files across all projects.
     * 
     * @param limit The maximum number of files to return
     * @return List of recently modified files
     */
    @Query("SELECT pf FROM ProjectFile pf ORDER BY pf.dateDerniereModification DESC")
    List<ProjectFile> findMostRecentlyModified(@Param("limit") int limit);
    
    /**
     * Finds files by original filename (before encryption/compression).
     * 
     * @param nomFichierOriginal The original filename
     * @return Optional containing the file if found
     */
    Optional<ProjectFile> findByNomFichierOriginal(String nomFichierOriginal);
    
    /**
     * Counts files by directory ID.
     * 
     * @param directoryId The directory ID
     * @return Number of files in the directory
     */
    long countByDirectoryId(String directoryId);
    
    /**
     * Counts files by file type and project.
     * 
     * @param projetId The project ID
     * @param typeFichier The file type
     * @return Number of files of the specified type in the project
     */
    @Query("SELECT COUNT(pf) FROM ProjectFile pf WHERE pf.directory.projetFileStructure.projet.projectID = :projetId " +
           "AND pf.typeFichier = :typeFichier")
    long countByProjetIdAndTypeFichier(@Param("projetId") String projetId, 
                                      @Param("typeFichier") ProjectFile.FileType typeFichier);
    
    /**
     * Checks if a file with the same name already exists in a directory.
     * 
     * @param directoryId The directory ID
     * @param nomFichier The filename
     * @return true if a file with the same name exists, false otherwise
     */
    boolean existsByDirectoryIdAndNomFichier(String directoryId, String nomFichier);
}