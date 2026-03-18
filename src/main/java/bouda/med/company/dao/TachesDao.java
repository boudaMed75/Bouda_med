package bouda.med.company.dao;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import bouda.med.company.models.Taches;
import io.lettuce.core.dynamic.annotation.Param;
import jakarta.transaction.Transactional;

@Repository
public interface TachesDao extends JpaRepository<Taches, String> {

        List<Taches> findByStepType(bouda.med.company.models.enums.StepType stepType);

        Optional<Taches> findTopByOrderByIdDesc();

        List<Taches> findByChapitreId(String chapitreId);

        List<Taches> findByChapitreIdOrderByTacheOrderAsc(String chapitreId);

        @Query("SELECT MAX(t.tacheOrder) FROM Taches t WHERE t.chapitre.id = :chapitreId")
        Integer findMaxOrderByChapitreId(@Param("chapitreId") String chapitreId);

        @Modifying
        @Transactional
        @Query("UPDATE Taches t SET t.tacheOrder = t.tacheOrder - 1 " +
                        "WHERE t.chapitre.id = :chapitreId AND t.tacheOrder > :deletedOrder")
        void reorganizeOrdersAfterDelete(@Param("chapitreId") String chapitreId,
                        @Param("deletedOrder") int deletedOrder);

        @Modifying
        @Transactional
        @Query("UPDATE Taches t SET t.tacheOrder = t.tacheOrder - 1 " +
                        "WHERE t.chapitre.id = :chapitreId AND t.tacheOrder BETWEEN :start AND :end")
        void decrementOrdersInRange(@Param("chapitreId") String chapitreId,
                        @Param("start") int start,
                        @Param("end") int end);

        @Modifying
        @Transactional
        @Query("UPDATE Taches t SET t.tacheOrder = t.tacheOrder + 1 " +
                        "WHERE t.chapitre.id = :chapitreId AND t.tacheOrder BETWEEN :start AND :end")
        void incrementOrdersInRange(@Param("chapitreId") String chapitreId,
                        @Param("start") int start,
                        @Param("end") int end);

        Optional<Taches> findByChapitreIdAndTacheOrder(String chapitreId, int tacheOrder);

        // Dans TachesDao.java

        int countByChapitreId(String chapitreId);

        @Modifying
        @Transactional
        @Query("UPDATE Taches t SET t.tacheOrder = :newOrder WHERE t.id = :tacheId")
        void updateTacheOrder(@Param("tacheId") String tacheId, @Param("newOrder") int newOrder);

        // Dans TachesDao.java

        @Query("SELECT t FROM Taches t WHERE t.id = :tacheId AND t.chapitre.id = :chapitreId")
        Optional<Taches> findByIdAndChapitreId(@Param("tacheId") String tacheId,
                        @Param("chapitreId") String chapitreId);

        @Query("SELECT COUNT(t) > 0 FROM Taches t WHERE t.id = :tacheId AND t.chapitre.id = :chapitreId")
        boolean existsByIdAndChapitreId(@Param("tacheId") String tacheId,
                        @Param("chapitreId") String chapitreId);

        // Dans TachesDao.java

        @Query("SELECT t FROM Taches t WHERE t.chapitre.id = :chapitreId AND t.tacheOrder = :order")
        Optional<Taches> findByChapitreIdAndOrder(@Param("chapitreId") String chapitreId,
                        @Param("order") int order);

        @Query("SELECT t FROM Taches t WHERE t.chapitre.id = :chapitreId AND t.tacheOrder < :currentOrder ORDER BY t.tacheOrder DESC")
        List<Taches> findPreviousTaches(@Param("chapitreId") String chapitreId,
                        @Param("currentOrder") int currentOrder);

        // Trouver les tâches d'un utilisateur dans une période
        @Query("SELECT t FROM Taches t WHERE t.chapitre.sousModules.module.encadrant.id = :userId " +
                        "AND t.dateValidation BETWEEN :startDate AND :endDate " +
                        "AND t.completed = true")
        List<Taches> findByUserIdAndDateValidationBetween(
                        @Param("userId") String userId,
                        @Param("startDate") LocalDateTime startDate,
                        @Param("endDate") LocalDateTime endDate);

        // Trouver les tâches par projet
        @Query("SELECT t FROM Taches t WHERE t.chapitre.sousModules.module.projet.id = :projetId")
        List<Taches> findByProjetId(@Param("projetId") String projetId);

        // Trouver les tâches par module
        @Query("SELECT t FROM Taches t WHERE t.chapitre.sousModules.module.id = :moduleId")
        List<Taches> findByModuleId(@Param("moduleId") String moduleId);

        // Dernières tâches complétées pour un projet
        @Query("SELECT t FROM Taches t WHERE t.chapitre.sousModules.module.projet.id = :projetId " +
                        "AND t.completed = true ORDER BY t.dateValidation DESC")
        List<Taches> findRecentCompletedByProjetId(@Param("projetId") String projetId);

        @Query("SELECT t FROM Taches t WHERE t.chapitre.sousModules.module.encadrant.id = :userId")
        List<Taches> findByUserId(@Param("userId") String userId);

        @Query("SELECT t FROM Taches t WHERE t.chapitre.sousModules.id = :sousModuleId")
        List<Taches> findBySousModuleId(@Param("sousModuleId") String sousModuleId);

        /**
         * Delete all tasks by chapter ID
         */
        @Modifying
        @Transactional
        @Query("DELETE FROM Taches t WHERE t.chapitre.id = :chapitreId")
        void deleteByChapitreId(@Param("chapitreId") String chapitreId);

        @Query("SELECT MAX(t.tacheOrder) FROM Taches t WHERE t.chapitre.id = :chapitreId")
        Optional<Integer> findMaxTacheOrderByChapitreId(@Param("chapitreId") String chapitreId);

        @Query("SELECT t FROM Taches t WHERE t.chapitre.sousModules.module.encadrant.id = :userId " +
                        "AND t.chapitre.sousModules.module.projet.projectID = :projetId " +
                        "AND t.completed = :completed " +
                        "ORDER BY t.dateValidation DESC")
        List<Taches> findByEncadrantIdProjetIdAndStatus(@Param("userId") String userId,
                        @Param("projetId") String projetId,
                        @Param("completed") boolean completed);
}