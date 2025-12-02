package bouda.med.company.repositories.filemanagement;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import bouda.med.company.models.filemanagement.ProjetFileStructure;

/**
 * Repository interface for ProjetFileStructure entity operations.
 * Handles database operations for project file structures.
 */
@Repository
public interface ProjetFileStructureRepository extends JpaRepository<ProjetFileStructure, String> {
    
    /**
     * Finds the file structure by project ID.
     * 
     * @param projetId The project ID
     * @return Optional containing the file structure if found
     */
    Optional<ProjetFileStructure> findByProjetProjectID(String projetId);
    
    /**
     * Finds all active file structures.
     * 
     * @return List of active file structures
     */
    List<ProjetFileStructure> findByEstActifTrue();
    
    /**
     * Finds file structures by name containing the specified text (case-insensitive).
     * 
     * @param nom The text to search for in the name
     * @return List of matching file structures
     */
    @Query("SELECT pfs FROM ProjetFileStructure pfs WHERE LOWER(pfs.nom) LIKE LOWER(CONCAT('%', :nom, '%'))")
    List<ProjetFileStructure> findByNomContainingIgnoreCase(@Param("nom") String nom);
    
    /**
     * Finds file structures by project name containing the specified text (case-insensitive).
     * 
     * @param projetNom The text to search for in the project name
     * @return List of matching file structures
     */
    @Query("SELECT pfs FROM ProjetFileStructure pfs WHERE LOWER(pfs.projet.name) LIKE LOWER(CONCAT('%', :projetNom, '%'))")
    List<ProjetFileStructure> findByProjetNomContainingIgnoreCase(@Param("projetNom") String projetNom);
    
    /**
     * Finds file structures with encryption enabled.
     * 
     * @return List of file structures with encryption enabled
     */
    List<ProjetFileStructure> findByEncryptionEnabledTrue();
    
    /**
     * Finds file structures with compression enabled.
     * 
     * @return List of file structures with compression enabled
     */
    List<ProjetFileStructure> findByCompressionEnabledTrue();
    
    /**
     * Finds file structures by structure version.
     * 
     * @param version The structure version
     * @return List of file structures with the specified version
     */
    List<ProjetFileStructure> findByStructureVersion(Integer version);
    
    /**
     * Counts the number of active file structures.
     * 
     * @return Number of active file structures
     */
    long countByEstActifTrue();
    
    /**
     * Counts the total number of files across all file structures for a project.
     * 
     * @param projetId The project ID
     * @return Total number of files
     */
    @Query("SELECT COALESCE(SUM(pfs.nombreTotalFichiers), 0) FROM ProjetFileStructure pfs WHERE pfs.projet.projectID = :projetId")
    Long getTotalFileCountByProject(@Param("projetId") String projetId);
    
    /**
     * Gets the total storage size across all file structures for a project.
     * 
     * @param projetId The project ID
     * @return Total storage size in bytes
     */
    @Query("SELECT COALESCE(SUM(pfs.tailleTotaleBytes), 0) FROM ProjetFileStructure pfs WHERE pfs.projet.projectID = :projetId")
    Long getTotalStorageSizeByProject(@Param("projetId") String projetId);
    
    /**
     * Finds file structures with large storage usage (above specified size in bytes).
     * 
     * @param sizeThreshold Size threshold in bytes
     * @return List of file structures with large storage usage
     */
    @Query("SELECT pfs FROM ProjetFileStructure pfs WHERE pfs.tailleTotaleBytes > :sizeThreshold")
    List<ProjetFileStructure> findLargeFileStructures(@Param("sizeThreshold") Long sizeThreshold);
    
    /**
     * Gets file structure statistics grouped by encryption and compression settings.
     * 
     * @return List of statistics objects
     */
    @Query("SELECT pfs.encryptionEnabled, pfs.compressionEnabled, COUNT(pfs), " +
           "COALESCE(SUM(pfs.nombreTotalFichiers), 0), COALESCE(SUM(pfs.tailleTotaleBytes), 0) " +
           "FROM ProjetFileStructure pfs " +
           "GROUP BY pfs.encryptionEnabled, pfs.compressionEnabled")
    List<Object[]> getFileStructureStatistics();
    
    /**
     * Checks if a project already has a file structure.
     * 
     * @param projetId The project ID
     * @return true if the project has a file structure, false otherwise
     */
    boolean existsByProjetProjectID(String projetId);
    
    /**
     * Finds file structures created within a date range.
     * 
     * @param startDate Start date
     * @param endDate End date
     * @return List of file structures created within the date range
     */
    @Query("SELECT pfs FROM ProjetFileStructure pfs WHERE pfs.createdDate BETWEEN :startDate AND :endDate")
    List<ProjetFileStructure> findByCreatedDateBetween(@Param("startDate") java.time.LocalDateTime startDate, 
                                                       @Param("endDate") java.time.LocalDateTime endDate);
    
    /**
     * Finds file structures with specific structure version and active status.
     * 
     * @param version The structure version
     * @param estActif Active status
     * @return List of matching file structures
     */
    List<ProjetFileStructure> findByStructureVersionAndEstActif(Integer version, Boolean estActif);
}