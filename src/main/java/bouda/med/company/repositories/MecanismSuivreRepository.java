package bouda.med.company.repositories;

import bouda.med.company.models.MecanismSuivre;
import bouda.med.company.models.ResultatRenion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MecanismSuivreRepository extends JpaRepository<MecanismSuivre, String> {
    List<MecanismSuivre> findByResult(ResultatRenion result);
}
