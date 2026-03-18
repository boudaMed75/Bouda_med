package bouda.med.company.services.periodes;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import bouda.med.company.DTO.periode.*;
import bouda.med.company.dao.PeriodeExamenRepository;
import bouda.med.company.dao.PeriodePreparationRepository;
import bouda.med.company.dao.ProjetDao;
import bouda.med.company.models.EmploiDuTemps;
import bouda.med.company.models.PeriodeExamen;
import bouda.med.company.models.PeriodePreparation;
import bouda.med.company.models.Projet;
import bouda.med.company.models.TypeEmploiDuTemps;
import bouda.med.company.models.TypeExamen;
import bouda.med.company.services.emploidutemps.EmploiDuTempsService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class PeriodeServiceImpl implements PeriodeService {

    private final ProjetDao projetRepository;
    private final PeriodeExamenRepository examenRepository;
    private final PeriodePreparationRepository preparationRepository;
    private final EmploiDuTempsService emploiDuTempsService ;

    // ========================================================================
    // GESTION PERIODE EXAMEN
    // ========================================================================

    @Override
    public PeriodeExamenResDto ajouterPeriodeExamen(String projetId, PeriodeExamenReqDto dto) {
        Projet projet = projetRepository.findById(projetId)
                .orElseThrow(() -> new EntityNotFoundException("Projet introuvable avec l'ID : " + projetId));

        PeriodeExamen entity = PeriodeExamen.builder()
                .type(dto.getType())
                .projet(projet)
                .build();
        entity.setDateDebut(dto.getDateDebut());
        entity.setDateFin(dto.getDateFin());

        // La validation des dates (Dimanche->Lundi) se fait automatiquement via @PrePersist dans l'entité
        PeriodeExamen saved = examenRepository.save(entity);

        EmploiDuTemps emploi = emploiDuTempsService.creerEmploiDuTemps(projetId,"Emploi du temps examen " + entity.getType() ,"emploi du temps pour " + entity.getType(),entity.getDateDebut(),entity.getDateFin(),entity.getType().equals(TypeExamen.FINAL) ? TypeEmploiDuTemps.EXAMEN_FINAL : TypeEmploiDuTemps.PERIODE_PREPARATION);
        return mapExamenToRes(saved);
    }

    @Override
    public PeriodeExamenResDto modifierPeriodeExamen(String periodeId, PeriodeExamenReqDto dto) {
        PeriodeExamen entity = examenRepository.findById(periodeId)
                .orElseThrow(() -> new EntityNotFoundException("Période d'examen introuvable"));

        entity.setDateDebut(dto.getDateDebut());
        entity.setDateFin(dto.getDateFin());
        entity.setType(dto.getType());

        PeriodeExamen updated = examenRepository.save(entity);
        return mapExamenToRes(updated);
    }

    @Override
    public void supprimerPeriodeExamen(String periodeId) {
        if (!examenRepository.existsById(periodeId)) {
            throw new EntityNotFoundException("Impossible de supprimer : Période introuvable");
        }
        examenRepository.deleteById(periodeId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PeriodeExamenResDto> getExamensByProjet(String projetId) {
        return examenRepository.findByProjetProjectID(projetId).stream()
                .map(this::mapExamenToRes)
                .collect(Collectors.toList());
    }

    // ========================================================================
    // GESTION PERIODE PREPARATION
    // ========================================================================

    @Override
    public PeriodePreparationResDto ajouterPeriodePreparation(String projetId, PeriodePreparationReqDto dto) {
        Projet projet = projetRepository.findById(projetId)
                .orElseThrow(() -> new EntityNotFoundException("Projet introuvable avec l'ID : " + projetId));

        PeriodePreparation entity = PeriodePreparation.builder()
                
                .description(dto.getDescription())
                .projet(projet)
                .build();
        entity.setDateDebut(dto.getDateDebut());
        entity.setDateFin(dto.getDateFin());
        PeriodePreparation saved = preparationRepository.save(entity);


        EmploiDuTemps emploi = emploiDuTempsService.creerEmploiDuTemps(projetId,"Emploi du temps pour la semaine de preparation "  ,"emploi du temps pour la preparation " ,entity.getDateDebut(),entity.getDateFin(),TypeEmploiDuTemps.PERIODE_PREPARATION);
        return mapPrepaToRes(saved);
    }

    @Override
    public PeriodePreparationResDto modifierPeriodePreparation(String periodeId, PeriodePreparationReqDto dto) {
        PeriodePreparation entity = preparationRepository.findById(periodeId)
                .orElseThrow(() -> new EntityNotFoundException("Période de préparation introuvable"));

        entity.setDateDebut(dto.getDateDebut());
        entity.setDateFin(dto.getDateFin());
        entity.setDescription(dto.getDescription());

        PeriodePreparation updated = preparationRepository.save(entity);
        return mapPrepaToRes(updated);
    }

    @Override
    public void supprimerPeriodePreparation(String periodeId) {
        if (!preparationRepository.existsById(periodeId)) {
            throw new EntityNotFoundException("Impossible de supprimer : Période introuvable");
        }
        preparationRepository.deleteById(periodeId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PeriodePreparationResDto> getPreparationsByProjet(String projetId) {
        return preparationRepository.findByProjetProjectID(projetId).stream()
                .map(this::mapPrepaToRes)
                .collect(Collectors.toList());
    }

    // ========================================================================
    // MAPPERS PRIVÉS (Entity -> Response DTO)
    // ========================================================================

    private PeriodeExamenResDto mapExamenToRes(PeriodeExamen entity) {
        return PeriodeExamenResDto.builder()
                .id(entity.getId())
                .dateDebut(entity.getDateDebut())
                .dateFin(entity.getDateFin())
                .type(entity.getType())
                .projetId(entity.getProjet().getProjectID())
                .build();
    }

    private PeriodePreparationResDto mapPrepaToRes(PeriodePreparation entity) {
        return PeriodePreparationResDto.builder()
                .id(entity.getId())
                .dateDebut(entity.getDateDebut())
                .dateFin(entity.getDateFin())
                .description(entity.getDescription())
                .projetId(entity.getProjet().getProjectID())
                // ICI : Ajout du nom du projet comme demandé
                .nomProjet(entity.getProjet().getName()) 
                .build();
    }
}