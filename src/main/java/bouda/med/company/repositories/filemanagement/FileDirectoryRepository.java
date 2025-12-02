package bouda.med.company.repositories.filemanagement;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import bouda.med.company.models.filemanagement.FileDirectory;

/**
 * Repository interface for FileDirectory entity operations.
 * Handles database operations for file directories within project structures.
 */
@Repository
public interface FileDirectoryRepository extends JpaRepository<FileDirectory, String> {
    
    /**
     * Finds directories by project file structure ID.
     * 
     * @param projetFileStructureId The project file structure ID
     * @return List of directories in the file structure
     */
    List<FileDirectory> findByProjetFileStructureId(String projetFileStructureId);
    
    /**
     * Finds root directories (no parent) by project file structure ID.
     * 
     * @param projetFileStructureId The project file structure ID
     * @return List of root directories
     */
    List<FileDirectory> findByProjetFileStructureIdAndParentDirectoryIsNull(String projetFileStructureId);
    
    /**
     * Finds subdirectories by parent directory ID.
     * 
     * @param parentDirectoryId The parent directory ID
     * @return List of subdirectories
     */
    List<FileDirectory> findByParentDirectoryId(String parentDirectoryId);
    
    /**
     * Finds directories by type within a project file structure.
     * 
     * @param projetFileStructureId The project file structure ID
     * @param type The directory type
     * @return List of directories of the specified type
     */
    List<FileDirectory> findByProjetFileStructureIdAndType(String projetFileStructureId, FileDirectory.DirectoryType type);
    
    /**
     * Finds active directories by project file structure ID.
     * 
     * @param projetFileStructureId The project file structure ID
     * @return List of active directories
     */
    List<FileDirectory> findByProjetFileStructureIdAndEstActifTrue(String projetFileStructureId);
    
    /**
     * Finds directories by name containing the specified text (case-insensitive).
     * 
     * @param nom The text to search for in the directory name
     * @return List of matching directories
     */
    @Query("SELECT fd FROM FileDirectory fd WHERE LOWER(fd.nom) LIKE LOWER(CONCAT('%', :nom, '%'))")
    List<FileDirectory> findByNomContainingIgnoreCase(@Param("nom") String nom);
    
    /**
     * Finds directories by complete path.
     * 
     * @param cheminComplet The complete path
     * @return Optional containing the directory if found
     */
    Optional<FileDirectory> findByCheminComplet(String cheminComplet);
    
    /**
     * Finds directories by depth level within a project file structure.
     * 
     * @param projetFileStructureId The project file structure ID
     * @param niveauProfondeur The depth level
     * @return List of directories at the specified depth
     */
    List<FileDirectory> findByProjetFileStructureIdAndNiveauProfondeur(String projetFileStructureId, Integer niveauProfondeur);
    
    /**
     * Finds directories with file count above the specified threshold.
     * 
     * @param threshold The file count threshold
     * @return List of directories with many files
     */
    @Query("SELECT fd FROM FileDirectory fd WHERE fd.nombreTotalFichiers > :threshold")
    List<FileDirectory> findDirectoriesWithManyFiles(@Param("threshold") Integer threshold);
    
    /**
     * Finds directories with storage size above the specified threshold.
     * 
     * @param sizeThreshold The size threshold in bytes
     * @return List of directories with large storage usage
     */
    @Query("SELECT fd FROM FileDirectory fd WHERE fd.tailleTotaleBytes > :sizeThreshold")
    List<FileDirectory> findLargeDirectories(@Param("sizeThreshold") Long sizeThreshold);
    
    /**
     * Finds empty directories (no files and no subdirectories).
     * 
     * @param projetFileStructureId The project file structure ID
     * @return List of empty directories
     */
    @Query("SELECT fd FROM FileDirectory fd WHERE fd.projetFileStructure.id = :projetFileStructureId " +
           "AND fd.nombreTotalFichiers = 0 AND fd.nombreSousDossiers = 0")
    List<FileDirectory> findEmptyDirectories(@Param("projetFileStructureId") String projetFileStructureId);
    
    /**
     * Finds protected directories.
     * 
     * @return List of protected directories
     */
    List<FileDirectory> findByEstProtegeTrue();
    
    /**
     * Finds directories by project ID through the file structure relationship.
     * 
     * @param projetId The project ID
     * @return List of directories in the project
     */
    @Query("SELECT fd FROM FileDirectory fd WHERE fd.projetFileStructure.projet.projectID = :projetId")
    List<FileDirectory> findByProjetId(@Param("projetId") String projetId);
    
    /**
     * Finds meetings directories across all projects.
     * 
     * @return List of meetings directories
     */
    List<FileDirectory> findByType(FileDirectory.DirectoryType type);
    
    /**
     * Gets directory statistics by type.
     * 
     * @return List of statistics grouped by directory type
     */
    @Query("SELECT fd.type, COUNT(fd), COALESCE(SUM(fd.nombreTotalFichiers), 0), " +
           "COALESCE(SUM(fd.tailleTotaleBytes), 0) FROM FileDirectory fd GROUP BY fd.type")
    List<Object[]> getDirectoryStatisticsByType();
    
    /**
     * Finds the deepest directories (maximum depth level).
     * 
     * @param projetFileStructureId The project file structure ID
     * @return List of directories at the maximum depth
     */
    @Query("SELECT fd FROM FileDirectory fd WHERE fd.projetFileStructure.id = :projetFileStructureId " +
           "AND fd.niveauProfondeur = (SELECT MAX(fd2.niveauProfondeur) FROM FileDirectory fd2 " +
           "WHERE fd2.projetFileStructure.id = :projetFileStructureId)")
    List<FileDirectory> findDeepestDirectories(@Param("projetFileStructureId") String projetFileStructureId);
    
    /**
     * Finds directories by name and type within a project file structure.
     * 
     * @param projetFileStructureId The project file structure ID
     * @param nom The directory name
     * @param type The directory type
     * @return Optional containing the directory if found
     */
    Optional<FileDirectory> findByProjetFileStructureIdAndNomAndType(String projetFileStructureId, 
                                                                    String nom, 
                                                                    FileDirectory.DirectoryType type);
    
    /**
     * Counts directories by type within a project file structure.
     * 
     * @param projetFileStructureId The project file structure ID
     * @param type The directory type
     * @return Number of directories of the specified type
     */
    long countByProjetFileStructureIdAndType(String projetFileStructureId, FileDirectory.DirectoryType type);
    
    /**
     * Finds all subdirectories recursively for a given parent directory.
     * Note: This is a simplified version. For full recursive functionality,
     * consider using application-level recursion.
     */
    @Query("SELECT fd FROM FileDirectory fd WHERE fd.parentDirectory.id = :parentDirectoryId")
    List<FileDirectory> findAllSubdirectoriesRecursive(@Param("parentDirectoryId") String parentDirectoryId);
    
    /**
     * Finds directories ordered by modification date (most recent first).
     * 
     * @param projetFileStructureId The project file structure ID
     * @return List of directories ordered by modification date
     */
    List<FileDirectory> findByProjetFileStructureIdOrderByDerniereModificationDesc(String projetFileStructureId);
    
    /**
     * Finds directories with specific name pattern.
     * 
     * @param pattern The name pattern (SQL LIKE pattern)
     * @return List of directories matching the pattern
     */
    @Query("SELECT fd FROM FileDirectory fd WHERE fd.nom LIKE :pattern")
    List<FileDirectory> findByNomPattern(@Param("pattern") String pattern);
    
    /**
     * Checks if a directory path already exists in a project file structure.
     * 
     * @param projetFileStructureId The project file structure ID
     * @param cheminComplet The complete path
     * @return true if the path exists, false otherwise
     */
    boolean existsByProjetFileStructureIdAndCheminComplet(String projetFileStructureId, String cheminComplet);
}