package bouda.med.company.dao;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import bouda.med.company.models.Projet;
import bouda.med.company.models.Renion;

@Repository
public interface RenionDao extends JpaRepository<Renion, String> {

       Optional<Renion> findTopByOrderByIdDesc();

       List<Renion> findByProjetRenion(Projet projetRenion);

       List<Renion> findByProjetRenionProjectID(String projectID);

       // Méthodes pour la génération automatique de réunions
       void deleteByProjetRenionAndType(Projet projetRenion, Renion.TypeReunion type);

       List<Renion> findByProjetRenionAndType(Projet projetRenion, Renion.TypeReunion type);

       // Méthodes pour les notifications de réunions du weekend et par date
       List<Renion> findByProjetRenionAndDate(Projet projetRenion, Date date);

       @Query("SELECT r FROM Renion r WHERE r.projetRenion = :projet AND DATE(r.date) = DATE(:date)")
       List<Renion> findByProjetRenionAndDateOnly(@Param("projet") Projet projetRenion, @Param("date") Date date);

       @Query("SELECT r FROM Renion r WHERE DATE(r.date) = DATE(:date) AND r.statut != 'ANNULEE'")
       List<Renion> findAllByDateAndNotCancelled(@Param("date") Date date);

       @Query("SELECT r FROM Renion r WHERE r.projetRenion.projectID IN :projectIds AND DATE(r.date) = DATE(:date) AND r.statut != 'ANNULEE'")
       List<Renion> findByProjectIdsAndDateAndNotCancelled(@Param("projectIds") List<String> projectIds,
                     @Param("date") Date date);

       // --- Méthodes pour trouver les réunions à venir pour un utilisateur (Basé sur
       // le rôle) ---

       @Query("SELECT DISTINCT r FROM Renion r " +
                     "WHERE (r.projetRenion.chef.id = :userId " +
                     "  OR r.projetRenion.projectID IN (" +
                     "      SELECT m.projet.projectID FROM Modules m WHERE m.encadrant.id = :userId" +
                     "  ) )" +
                     "AND r.date BETWEEN :startDate AND :endDate " +
                     "AND r.statut != 'ANNULEE' " +
                     "ORDER BY r.date ASC")
       List<Renion> findUpcomingMeetingsForUser(@Param("userId") String userId,
                     @Param("startDate") Date startDate,
                     @Param("endDate") Date endDate);

       /**
        * CORRIGÉ : Récupère la liste des réunions non annulées futures, triées par
        * date.
        * Le service prendra la première. Retourne List<Renion> pour éviter l'erreur
        * d'unicité.
        */
       // AVANT (Cause l'erreur si plusieurs réunions ont la même date/heure la plus
       // proche)
       /*
        * @Query(value = "SELECT r FROM Renion r " +
        * "WHERE (r.projetRenion.chef.id = :userId OR r.projetRenion.projectID IN (SELECT m.projet.projectID FROM Modules m WHERE m.encadrant.id = :userId))"
        * +
        * "AND r.date > :currentDate " +
        * "AND r.statut != 'ANNULEE' " +
        * "ORDER BY r.date ASC")
        * Optional<Renion> findNextMeetingForUser(@Param("userId") String userId,
        * 
        * @Param("currentDate") Date currentDate);
        */

       // APRÈS (Utilisation de findFirst pour garantir 1 résultat, sans @Query)
       Optional<Renion> findFirstByDateAfterAndStatutIsNotAndProjetRenionChefIdOrProjetRenionProjectIDInOrderByDateAsc(
                     @Param("currentDate") Date currentDate,
                     @Param("statut") Renion.StatutReunion statut, // Assurez-vous que Renion.StatutReunion est
                                                                   // accessible
                     @Param("userId") String userId,
                     @Param("projectIds") List<String> projectIds // Nécessite une pré-recherche des Project IDs
       );

       // OU MIEUX : Utiliser l'ancienne @Query et ajouter le LIMIT directement via
       // @Query (Méthode 2)
       // Cette méthode est plus propre si vous ne voulez pas exposer une longue
       // signature de méthode.
       @Query("SELECT r FROM Renion r " +
                     "WHERE (r.projetRenion.chef.id = :userId " +
                     "  OR r.projetRenion.projectID IN (" +
                     "       SELECT m.projet.projectID FROM Modules m WHERE m.encadrant.id = :userId" +
                     " ) )" +
                     "AND r.date > :currentDate " +
                     "AND r.statut != 'ANNULEE' " +
                     "ORDER BY r.date ASC " +
                     "LIMIT 1"// <--- AJOUTER LIMIT 1 (Fonctionne avec MySQL, PostgreSQL, etc.)
                    ) // <--- Nécessaire si vous utilisez LIMIT (varie selon l'implémentation JPA)
       Optional<Renion> findNextMeetingForUserNative(@Param("userId") String userId,
                     @Param("currentDate") Date currentDate);

       // OU MÉTHODE 3 (JPQL standard) : Laisser la requête telle quelle et s'assurer
       // que Hibernate n'extrait que le premier
       // C'est le comportement par défaut de Spring Data JPA/Hibernate lorsque le type
       // de retour est Optional<T>
       // et qu'il y a un ORDER BY. Le problème est que si le SGBD trouve plusieurs
       // lignes EXAEQUO à la même date/heure, l'erreur survient.

       // L'approche la plus fiable en Spring Data JPA (sans toucher au SQL natif) est
       // d'utiliser findFirst/findTop.
       // Cependant, si nous voulons conserver l'annotation @Query, nous allons
       // modifier le service pour utiliser Query.setMaxResults.

       // Méthode pour trouver les réunions par type et plage de dates
       @Query("SELECT r FROM Renion r WHERE r.type = :type " +
                     "AND r.date BETWEEN :startDate AND :endDate " +
                     "AND r.statut != 'ANNULEE' " +
                     "ORDER BY r.date ASC")
       List<Renion> findByTypeAndDateBetween(@Param("type") Renion.TypeReunion type,
                     @Param("startDate") Date startDate,
                     @Param("endDate") Date endDate);
}