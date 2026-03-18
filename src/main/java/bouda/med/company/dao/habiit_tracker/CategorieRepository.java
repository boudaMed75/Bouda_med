package bouda.med.company.dao.habiit_tracker;

import bouda.med.company.models.habiit_tracker.Categorie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CategorieRepository extends JpaRepository<Categorie, Long> {
    Optional<Categorie> findByNom(String nom);

    boolean existsByNom(String nom);
}
