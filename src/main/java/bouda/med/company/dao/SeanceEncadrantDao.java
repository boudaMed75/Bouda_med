package bouda.med.company.dao;

import bouda.med.company.models.Seance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface SeanceEncadrantDao extends JpaRepository<Seance, String> {

       @Query("SELECT s FROM Seance s " +
                     "WHERE s.module.encadrant.id = :encadrantId " +
                     "AND s.module.projet.projectID = :projetId " +
                     "ORDER BY s.emploiDuTemps.dateDebut, s.jourSemaine, s.heureDebut")
       List<Seance> findActiveSeancesByEncadrantAndProjet(
                     @Param("encadrantId") String encadrantId,
                     @Param("projetId") String projetId);

       // Version alternative si on veut TOUS les projets actifs confondus
       @Query("SELECT s FROM Seance s " +
                     "WHERE s.module.encadrant.id = :encadrantId " +
                     "AND s.emploiDuTemps.projet.isActive = true " +
                     "AND s.emploiDuTemps.estActif = true " +
                     "AND s.emploiDuTemps.dateFin >= :currentDate " +
                     "ORDER BY s.emploiDuTemps.projet.name, s.emploiDuTemps.dateDebut, s.jourSemaine, s.heureDebut")
       List<Seance> findAllActiveSeancesByEncadrant(
                     @Param("encadrantId") String encadrantId,
                     @Param("currentDate") Date currentDate);
}
