package bouda.med.company.encadrantsServices.seance;

import bouda.med.company.DTO.encadrantSeance.EncadrantSeanceResDto;
import java.util.List;

public interface EncadrantSeanceService {
    
    /**
     * Récupère toutes les séances actives planifiées pour l'encadrant connecté
     * dans un projet spécifique.
     * @param projetId L'identifiant du projet.
     * @return Liste de DTOs contenant les informations de la séance.
     */
    List<EncadrantSeanceResDto> getMesSeances(String projetId);

    /**
     * Récupère toutes les séances actives planifiées pour l'encadrant connecté
     * à travers tous les projets actifs.
     * @return Liste de DTOs contenant les informations de la séance.
     */
    List<EncadrantSeanceResDto> getToutesMesSeancesActives();
}
