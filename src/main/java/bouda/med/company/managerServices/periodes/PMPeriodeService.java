package bouda.med.company.managerServices.periodes;

import java.util.List;
import bouda.med.company.DTO.periode.*;

public interface PMPeriodeService {

    // --- GESTION PERIODE EXAMEN ---
    PeriodeExamenResDto ajouterPeriodeExamen(String projetId, PeriodeExamenReqDto dto);
    PeriodeExamenResDto modifierPeriodeExamen(String periodeId, PeriodeExamenReqDto dto);
    void supprimerPeriodeExamen(String periodeId);
    List<PeriodeExamenResDto> getExamensByProjet(String projetId);

    // --- GESTION PERIODE PREPARATION ---
    PeriodePreparationResDto ajouterPeriodePreparation(String projetId, PeriodePreparationReqDto dto);
    PeriodePreparationResDto modifierPeriodePreparation(String periodeId, PeriodePreparationReqDto dto);
    void supprimerPeriodePreparation(String periodeId);
    List<PeriodePreparationResDto> getPreparationsByProjet(String projetId);
}
