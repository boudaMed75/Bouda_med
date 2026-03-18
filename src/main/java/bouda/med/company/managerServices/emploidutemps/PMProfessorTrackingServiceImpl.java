package bouda.med.company.managerServices.emploidutemps;

import bouda.med.company.dao.ProgressionPedagogiqueDao;
import bouda.med.company.dao.SuiviSeanceDao;
import bouda.med.company.models.ProgressionPedagogique;
import bouda.med.company.models.Seance;
import bouda.med.company.models.SuiviSeance;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class PMProfessorTrackingServiceImpl implements PMProfessorTrackingService {

    private final ProgressionPedagogiqueDao progressionDao;
    private final SuiviSeanceDao suiviSeanceDao;

    @Override
    @Transactional(readOnly = true)
    public ProgressionPedagogique getLastProgressionForModule(String moduleId) {
        return progressionDao.findLastProgressionForModule(moduleId).orElse(null);
    }

    @Override
    public void saveProfessorTracking(String suiviSeanceId, List<ProgressionPedagogique> progressions) {
        SuiviSeance suiviSeance = suiviSeanceDao.findById(suiviSeanceId)
                .orElseThrow(() -> new EntityNotFoundException("SuiviSeance introuvable : " + suiviSeanceId));

        suiviSeance.setStatusReel(Seance.StatusSeance.TERMINEE);
        
        for (ProgressionPedagogique progression : progressions) {
            progression.setSuiviSeance(suiviSeance);
            progressionDao.save(progression);
        }

        suiviSeanceDao.save(suiviSeance);
    }
}
