package bouda.med.company.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import bouda.med.company.models.EmploiDuTemps;

@Repository
public interface EmploiDuTempsRepository extends JpaRepository<EmploiDuTemps, String> {
    
    /**
     * Trouve l'emploi du temps par ID de projet
     */
    Optional<EmploiDuTemps> findByProjetProjectID(String projetId);
    
    /**
     * Trouve tous les emplois du temps actifs
     */
    List<EmploiDuTemps> findByEstActifTrue();
    
    /**
     * Trouve les emplois du temps par nom (recherche partielle)
     */
    @Query("SELECT e FROM EmploiDuTemps e WHERE e.nom LIKE %:nom%")
    List<EmploiDuTemps> findByNomContaining(@Param("nom") String nom);
    
    /**
     * Trouve les emplois du temps d'un projet spécifique par nom du projet
     */
    @Query("SELECT e FROM EmploiDuTemps e WHERE e.projet.name LIKE %:projetNom%")
    List<EmploiDuTemps> findByProjetNomContaining(@Param("projetNom") String projetNom);
    
    /**
     * Compte le nombre d'emplois du temps actifs
     */
    long countByEstActifTrue();
    
    /**
     * Vérifie si un projet a déjà un emploi du temps
     */
    boolean existsByProjetProjectID(String projetId);
}