package bouda.med.company.managerServices.health.sousModule;

import java.util.List;

/**
 * Service de santé (health check) pour les sous-modules.
 * Vérifie que le nombre de chapitres créés correspond bien
 * au nombre de semaines écoulées depuis la date de début du sous-module.
 */
public interface SousModuleHealthService {

    /**
     * Vérifie la santé d'un sous-module spécifique.
     * Retourne une alerte si le nombre de chapitres est insuffisant,
     * ou null si le sous-module est en bonne santé.
     *
     * @param sousModuleId l'identifiant du sous-module à vérifier
     * @return une {@link SousModuleHealthAlert} si un problème est détecté, sinon null
     */
    SousModuleHealthAlert checkSousModule(String sousModuleId);

    /**
     * Vérifie la santé de tous les sous-modules d'un module donné.
     *
     * @param moduleId l'identifiant du module parent
     * @return la liste des alertes pour les sous-modules en retard
     */
    List<SousModuleHealthAlert> checkModule(String moduleId);

    /**
     * Vérifie la santé de tous les sous-modules d'un projet donné.
     *
     * @param projectId l'identifiant du projet
     * @return la liste des alertes pour les sous-modules en retard
     */
    List<SousModuleHealthAlert> checkProject(String projectId);
}
