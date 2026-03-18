package bouda.med.company.managerServices.emploidutemps;

import bouda.med.company.models.SuiviSeance;
import java.util.Date;

public interface PMAdminInterventionService {
    void cancelSession(String suiviId, String motif);
    SuiviSeance rescheduleSession(String suiviId, Date nouvelleDate, String motif);
}
