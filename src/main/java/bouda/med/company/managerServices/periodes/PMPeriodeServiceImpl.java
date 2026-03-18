package bouda.med.company.managerServices.periodes;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import bouda.med.company.DTO.periode.*;
import bouda.med.company.services.periodes.PeriodeService;
import bouda.med.company.security.SecurityUtils;
import bouda.med.company.exception.UnauthorizedOperationException;
import bouda.med.company.dao.PeriodeExamenRepository;
import bouda.med.company.dao.PeriodePreparationRepository;
import bouda.med.company.dao.ProjetDao;
import bouda.med.company.models.Projet;
import bouda.med.company.models.PeriodeExamen;
import bouda.med.company.models.PeriodePreparation;

import lombok.RequiredArgsConstructor;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class PMPeriodeServiceImpl implements PMPeriodeService {

    private final PeriodeService periodeService;
    private final SecurityUtils securityUtils;
    private final ProjetDao projetRepository;
    private final PeriodeExamenRepository examenRepository;
    private final PeriodePreparationRepository preparationRepository;

    private void verifierAccesProjet(String projetId) {
        String currentUserId = securityUtils.getCurrentUserIdOrThrow();
        Projet projet = projetRepository.findById(projetId)
                .orElseThrow(() -> new EntityNotFoundException("Projet introuvable"));
        if (projet.getChef() == null || !projet.getChef().getId().equals(currentUserId)) {
            throw new UnauthorizedOperationException("Accès refusé. Vous n'êtes pas le chef de ce projet.");
        }
    }

    private void verifierAccesExamen(String periodeId) {
        PeriodeExamen examen = examenRepository.findById(periodeId)
                .orElseThrow(() -> new EntityNotFoundException("Examen introuvable"));
        verifierAccesProjet(examen.getProjet().getProjectID());
    }

    private void verifierAccesPreparation(String periodeId) {
        PeriodePreparation prepa = preparationRepository.findById(periodeId)
                .orElseThrow(() -> new EntityNotFoundException("Préparation introuvable"));
        verifierAccesProjet(prepa.getProjet().getProjectID());
    }

    @Override
    public PeriodeExamenResDto ajouterPeriodeExamen(String projetId, PeriodeExamenReqDto dto) {
        verifierAccesProjet(projetId);
        return periodeService.ajouterPeriodeExamen(projetId, dto);
    }

    @Override
    public PeriodeExamenResDto modifierPeriodeExamen(String periodeId, PeriodeExamenReqDto dto) {
        verifierAccesExamen(periodeId);
        return periodeService.modifierPeriodeExamen(periodeId, dto);
    }

    @Override
    public void supprimerPeriodeExamen(String periodeId) {
        verifierAccesExamen(periodeId);
        periodeService.supprimerPeriodeExamen(periodeId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PeriodeExamenResDto> getExamensByProjet(String projetId) {
        verifierAccesProjet(projetId);
        return periodeService.getExamensByProjet(projetId);
    }

    @Override
    public PeriodePreparationResDto ajouterPeriodePreparation(String projetId, PeriodePreparationReqDto dto) {
        verifierAccesProjet(projetId);
        return periodeService.ajouterPeriodePreparation(projetId, dto);
    }

    @Override
    public PeriodePreparationResDto modifierPeriodePreparation(String periodeId, PeriodePreparationReqDto dto) {
        verifierAccesPreparation(periodeId);
        return periodeService.modifierPeriodePreparation(periodeId, dto);
    }

    @Override
    public void supprimerPeriodePreparation(String periodeId) {
        verifierAccesPreparation(periodeId);
        periodeService.supprimerPeriodePreparation(periodeId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PeriodePreparationResDto> getPreparationsByProjet(String projetId) {
        verifierAccesProjet(projetId);
        return periodeService.getPreparationsByProjet(projetId);
    }
}
