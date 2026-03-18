package bouda.med.company.managerServices.emploidutemps;

import bouda.med.company.models.ProgressionPedagogique;
import java.util.List;

public interface PMProfessorTrackingService {
    ProgressionPedagogique getLastProgressionForModule(String moduleId);
    void saveProfessorTracking(String suiviSeanceId, List<ProgressionPedagogique> progressions);
}
