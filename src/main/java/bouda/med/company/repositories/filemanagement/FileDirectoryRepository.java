package bouda.med.company.repositories.filemanagement;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import bouda.med.company.models.filemanagement.FileDirectory;

@Repository
public interface FileDirectoryRepository extends JpaRepository<FileDirectory, String> {
    
    List<FileDirectory> findByProjetFileStructureId(String projetFileStructureId);
    
    // Pour éviter les doublons
    Optional<FileDirectory> findByProjetFileStructureIdAndNomAndType(
            String projetFileStructureId, 
            String nom, 
            FileDirectory.DirectoryType type);

    /**
     * Trouve les dossiers vides.
     * CORRECTION CRITIQUE : Utilisation de "IS EMPTY" pour la liste.
     */
    @Query("SELECT fd FROM FileDirectory fd WHERE fd.projetFileStructure.projet.projectID = :projetId " +
           "AND fd.nombreTotalFichiers = 0 " +
           "AND fd.subDirectories IS EMPTY")
    List<FileDirectory> findEmptyDirectories(@Param("projetId") String projetId);

    // Statistiques simples
    @Query("SELECT fd.type, COUNT(fd), COALESCE(SUM(fd.nombreTotalFichiers), 0), " +
           "COALESCE(SUM(fd.tailleTotaleBytes), 0) FROM FileDirectory fd GROUP BY fd.type")
    List<Object[]> getDirectoryStatisticsByType();
}