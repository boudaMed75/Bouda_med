package bouda.med.company.encadrantsServices.seance;

import bouda.med.company.DTO.encadrantSeance.EncadrantSeanceResDto;
import bouda.med.company.dao.SeanceEncadrantDao;
import bouda.med.company.models.Seance;
import bouda.med.company.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EncadrantSeanceServiceImpl implements EncadrantSeanceService {

    private final SeanceEncadrantDao seanceDao;
    private final SecurityUtils securityUtils;

    @Override
    public List<EncadrantSeanceResDto> getMesSeances(String projetId) {

        System.out.println(projetId);
        String encadrantId = securityUtils.getCurrentUserIdOrThrow();
        Date currentDate = new Date();

        return seanceDao.findActiveSeancesByEncadrantAndProjet(encadrantId, projetId)
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<EncadrantSeanceResDto> getToutesMesSeancesActives() {
        String encadrantId = securityUtils.getCurrentUserIdOrThrow();
        Date currentDate = new Date();

        return seanceDao.findAllActiveSeancesByEncadrant(encadrantId, currentDate)
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    private EncadrantSeanceResDto mapToDto(Seance seance) {
        return EncadrantSeanceResDto.builder()
                .id(seance.getId())
                .heureDebut(seance.getHeureDebut())
                .heureFin(seance.getHeureFin())
                .jourSemaine(seance.getJourSemaine() != null ? seance.getJourSemaine().name() : null)
                .salle(seance.getSalle())
                .statusSeance(seance.getStatusSeance())
                .nomModule(seance.getModule() != null ? seance.getModule().getName() : null)
                .codeModule(seance.getModule() != null ? seance.getModule().getCode_module() : null)
                .nomEmploiDuTemps(seance.getEmploiDuTemps() != null ? seance.getEmploiDuTemps().getNom() : null)
                .typeEmploi(seance.getEmploiDuTemps() != null && seance.getEmploiDuTemps().getType() != null
                        ? seance.getEmploiDuTemps().getType().name()
                        : null)
                .typeSeance(seance.getTypeSeance())
                .build();
    }
}
