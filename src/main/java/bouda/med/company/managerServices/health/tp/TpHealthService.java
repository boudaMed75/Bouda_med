package bouda.med.company.managerServices.health.tp;

import java.util.List;

/**
 * Service de santé (health check) pour les Travaux Pratiques (TP).
 * Vérifie que le nombre de TPs créés correspond bien au nombre
 * de semaines écoulées depuis la date de début du sous-module, 
 * dans la limite de sa date de fin.
 */
public interface TpHealthService {

    /**
     * Vérifie la santé des TPs d'un sous-module spécifique.
     * Retourne une alerte si le nombre de TPs est insuffisant,
     * ou null si le sous-module est en bonne santé.
     *
     * @param sousModuleId l'identifiant du sous-module
     * @return une {@link TpHealthAlert} si un problème est détecté, sinon null
     */
    TpHealthAlert checkSousModule(String sousModuleId);

    /**
     * Vérifie la santé des TPs de tous les sous-modules d'un module donné.
     *
     * @param moduleId l'identifiant du module parent
     * @return la liste des alertes pour les sous-modules en retard
     */
    List<TpHealthAlert> checkModule(String moduleId);

    /**
     * Vérifie la santé des TPs de tous les sous-modules d'un projet donné.
     *
     * @param projectId l'identifiant du projet
     * @return la liste des alertes pour les sous-modules en retard
     */
    List<TpHealthAlert> checkProject(String projectId);
}
