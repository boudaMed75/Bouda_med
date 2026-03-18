package bouda.med.company.repositories.filemanagement;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import bouda.med.company.models.filemanagement.ProjetFileStructure;

@Repository
public interface ProjetFileStructureRepository extends JpaRepository<ProjetFileStructure, String> {
    
    Optional<ProjetFileStructure> findByProjetProjectID(String projetId);
    
    boolean existsByProjetProjectID(String projetId);
    
    List<ProjetFileStructure> findByEstActifTrue();
    
    @Query("SELECT pfs FROM ProjetFileStructure pfs WHERE LOWER(pfs.nom) LIKE LOWER(CONCAT('%', :nom, '%'))")
    List<ProjetFileStructure> findByNomContainingIgnoreCase(@Param("nom") String nom);
    
    // NOTE : Les méthodes liées au cryptage/compression ont été retirées 
    // car ces champs n'existent plus dans l'entité.
}