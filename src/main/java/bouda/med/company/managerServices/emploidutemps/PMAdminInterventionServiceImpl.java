package bouda.med.company.managerServices.emploidutemps;

import bouda.med.company.dao.SuiviSeanceDao;
import bouda.med.company.models.Seance;
import bouda.med.company.models.SuiviSeance;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

@Service
@RequiredArgsConstructor
@Transactional
public class PMAdminInterventionServiceImpl implements PMAdminInterventionService {

    private final SuiviSeanceDao suiviSeanceDao;

    @Override
    public void cancelSession(String suiviId, String motif) {
        SuiviSeance suivi = suiviSeanceDao.findById(suiviId)
                .orElseThrow(() -> new EntityNotFoundException("SuiviSeance introuvable : " + suiviId));
        
        suivi.setStatusReel(Seance.StatusSeance.ANNULEE);
        suivi.setMotifAnnulationOuReport(motif);
        
        suiviSeanceDao.save(suivi);
    }

    @Override
    public SuiviSeance rescheduleSession(String suiviId, Date nouvelleDate, String motif) {
        SuiviSeance original = suiviSeanceDao.findById(suiviId)
                .orElseThrow(() -> new EntityNotFoundException("SuiviSeance introuvable : " + suiviId));

        // Annuler la séance initiale
        original.setStatusReel(Seance.StatusSeance.REPORTEE);
        original.setMotifAnnulationOuReport(motif);

        // Créer la nouvelle séance de remplacement
        SuiviSeance remplacement = SuiviSeance.builder()
                .numeroSemaine(original.getNumeroSemaine())
                .dateReelle(nouvelleDate)
                .statusReel(Seance.StatusSeance.PLANIFIEE)
                .seancePlanifiee(original.getSeancePlanifiee())
                // .motifAnnulationOuReport("Session de remplacement pour: " + original.getId())
                .build();
        
        remplacement = suiviSeanceDao.save(remplacement);

        // Lier l'originale à la remplaçante
        original.setSeanceDeRemplacement(remplacement);
        suiviSeanceDao.save(original);

        return remplacement;
    }
}
