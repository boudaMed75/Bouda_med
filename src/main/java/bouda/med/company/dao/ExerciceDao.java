package bouda.med.company.dao;

import bouda.med.company.models.Exercice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExerciceDao extends JpaRepository<Exercice, String> {
    List<Exercice> findByTravauxDirigesId(String travauxDirigesId);

    List<Exercice> findByTravauxPratiquesId(String travauxPratiquesId);
}
