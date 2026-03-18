package bouda.med.company.managerServices.emploidutemps;

import bouda.med.company.DTO.emploidutemps.EmploiDuTempsRequestDto;
import bouda.med.company.DTO.emploidutemps.EmploiDuTempsResponseDto;
import bouda.med.company.DTO.emploidutemps.SeanceResponseDto;
import bouda.med.company.dao.ProjetDao;
import bouda.med.company.models.EmploiDuTemps;
import bouda.med.company.models.Projet;
import bouda.med.company.models.Seance;
import bouda.med.company.models.TypeEmploiDuTemps;
import bouda.med.company.models.access.ProjectAccessChecker;
import bouda.med.company.repositories.EmploiDuTempsRepository;
import bouda.med.company.repositories.SeanceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class PMEmploiDuTempsServiceImpl implements PMEmploiDuTempsService {

    private final EmploiDuTempsRepository emploiDuTempsRepository;
    private final SeanceRepository seanceRepository;
    private final ProjetDao projetRepository;
    private final ProjectAccessChecker projectAccessChecker;

    private void verifyProjectAccess(String projectId) {
        projectAccessChecker.verifyProjectAccess(projectId);
    }

    private void verifyEmploiDuTempsAccess(EmploiDuTemps edt) {
        if (edt.getProjet() != null) {
            verifyProjectAccess(edt.getProjet().getProjectID());
        } else {
            throw new RuntimeException("Accès refusé. Cet emploi du temps n'est pas lié à un projet.");
        }
    }

    @Override
    public EmploiDuTempsResponseDto creerEmploiDuTemps(EmploiDuTempsRequestDto dto) {
        verifyProjectAccess(dto.getProjetId());

        Projet projet = projetRepository.findById(dto.getProjetId())
                .orElseThrow(() -> new RuntimeException("Projet non trouvé avec l'ID: " + dto.getProjetId()));

        EmploiDuTemps edt = EmploiDuTemps.builder()
                .nom(dto.getNom())
                .description(dto.getDescription())
                .dateDebut(dto.getDateDebut())
                .dateFin(dto.getDateFin())
                .estActif(true)
                .projet(projet)
                .type(TypeEmploiDuTemps.NORMAL)
                .build();

        EmploiDuTemps savedEdt = emploiDuTempsRepository.save(edt);
        return mapToDto(savedEdt, List.of());
    }

    @Override
    @Transactional(readOnly = true)
    public EmploiDuTempsResponseDto getEmploiDuTempsById(String id) {
        EmploiDuTemps edt = emploiDuTempsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Emploi du temps non trouvé avec l'ID: " + id));

        verifyEmploiDuTempsAccess(edt);

        List<Seance> seances = seanceRepository.findByEmploiDuTempsIdOrderByJourSemaineAscHeureDebutAsc(id);
        return mapToDto(edt, seances);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmploiDuTempsResponseDto> getEmploiDuTempsParProjet(String projetId) {
        verifyProjectAccess(projetId);

        List<EmploiDuTemps> edtList = emploiDuTempsRepository.findByProjetProjectID(projetId);
        if (edtList.isEmpty()) {
            throw new RuntimeException("Aucun emploi du temps trouvé pour le projet: " + projetId);
        }

        return edtList.stream().map(edt -> {
            List<Seance> seances = seanceRepository.findByEmploiDuTempsIdOrderByJourSemaineAscHeureDebutAsc(edt.getId());
            return mapToDto(edt, seances);
        }).collect(Collectors.toList());
    }

    @Override
    public List<EmploiDuTempsResponseDto> getAllEmploiDuTempsPourChef() {
        // En principe on devrait chercher les projets du chef et retourner leurs EDT
        // Mais ProjectAccessChecker ne fournit pas la liste des projets du chef, on
        // peut le faire en injectant UserDao & SecurityUtils
        // Alternative : le contrôleur fournira l'id projet.
        // Pour rester simple et conforme :
        throw new UnsupportedOperationException("Utiliser getEmploiDuTempsParProjet avec l'ID du projet.");
    }

    @Override
    public EmploiDuTempsResponseDto updateEmploiDuTemps(String id, EmploiDuTempsRequestDto dto) {
        EmploiDuTemps edt = emploiDuTempsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Emploi du temps non trouvé avec l'ID: " + id));

        verifyEmploiDuTempsAccess(edt);

        // Si on change de projet
        if (dto.getProjetId() != null && !dto.getProjetId().equals(edt.getProjet().getProjectID())) {
            verifyProjectAccess(dto.getProjetId());
            Projet newProjet = projetRepository.findById(dto.getProjetId())
                    .orElseThrow(() -> new RuntimeException("Projet non trouvé"));
            edt.setProjet(newProjet);
        }

        edt.setNom(dto.getNom());
        edt.setDescription(dto.getDescription());
        edt.setDateDebut(dto.getDateDebut());
        edt.setDateFin(dto.getDateFin());

        EmploiDuTemps updatedEdt = emploiDuTempsRepository.save(edt);
        List<Seance> seances = seanceRepository.findByEmploiDuTempsIdOrderByJourSemaineAscHeureDebutAsc(id);

        return mapToDto(updatedEdt, seances);
    }

    @Override
    public EmploiDuTempsResponseDto toggleActif(String id) {
        EmploiDuTemps edt = emploiDuTempsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Emploi du temps non trouvé avec l'ID: " + id));

        verifyEmploiDuTempsAccess(edt);

        edt.setEstActif(!edt.getEstActif());
        EmploiDuTemps updatedEdt = emploiDuTempsRepository.save(edt);
        List<Seance> seances = seanceRepository.findByEmploiDuTempsIdOrderByJourSemaineAscHeureDebutAsc(id);

        return mapToDto(updatedEdt, seances);
    }

    @Override
    public void deleteEmploiDuTemps(String id) {
        EmploiDuTemps edt = emploiDuTempsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Emploi du temps non trouvé avec l'ID: " + id));

        verifyEmploiDuTempsAccess(edt);
        seanceRepository.deleteByEmploiDuTempsId(id);
        emploiDuTempsRepository.delete(edt);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getStatistiques(String id) {
        EmploiDuTemps edt = emploiDuTempsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Emploi du temps non trouvé avec l'ID: " + id));

        verifyEmploiDuTempsAccess(edt);

        List<Seance> seances = seanceRepository.findByEmploiDuTempsIdOrderByJourSemaineAscHeureDebutAsc(id);

        long planifiees = seances.stream().filter(s -> s.getStatusSeance() == Seance.StatusSeance.PLANIFIEE).count();
        long enCours = seances.stream().filter(s -> s.getStatusSeance() == Seance.StatusSeance.EN_COURS).count();
        long terminees = seances.stream().filter(s -> s.getStatusSeance() == Seance.StatusSeance.TERMINEE).count();
        long annulees = seances.stream().filter(s -> s.getStatusSeance() == Seance.StatusSeance.ANNULEE).count();
        long reportees = seances.stream().filter(s -> s.getStatusSeance() == Seance.StatusSeance.REPORTEE).count();

        return Map.of(
                "emploiDuTempsId", id,
                "totalSeances", seances.size(),
                "planifiees", planifiees,
                "enCours", enCours,
                "terminees", terminees,
                "annulees", annulees,
                "reportees", reportees);
    }

    private EmploiDuTempsResponseDto mapToDto(EmploiDuTemps edt, List<Seance> seances) {
        long planifiees = seances.stream().filter(s -> s.getStatusSeance() == Seance.StatusSeance.PLANIFIEE).count();
        long terminees = seances.stream().filter(s -> s.getStatusSeance() == Seance.StatusSeance.TERMINEE).count();
        long annulees = seances.stream().filter(s -> s.getStatusSeance() == Seance.StatusSeance.ANNULEE).count();
        long sansModule = seances.stream().filter(s -> s.getModule() == null).count();

        List<SeanceResponseDto> seanceDtos = seances.stream().map(seance -> {
            return SeanceResponseDto.builder()
                    .id(seance.getId())
                    .heureDebut(seance.getHeureDebut())
                    .heureFin(seance.getHeureFin())
                    .jourSemaine(seance.getJourSemaine())
                    .dateSeance(seance.getDateSeance())
                    .statusSeance(seance.getStatusSeance())
                    .typeSeance(seance.getTypeSeance())
                    .salle(seance.getSalle())
                    .notes(seance.getNotes())
                    .dureeMinutes(seance.getDureeMinutes())
                    .moduleId(seance.getModule() != null ? seance.getModule().getId() : null)
                    .moduleNom(seance.getModule() != null ? seance.getModule().getName() : null)
                    .emploiDuTempsId(edt.getId())
                    .emploiDuTempsNom(edt.getNom())
                    .build();
        }).collect(Collectors.toList());

        return EmploiDuTempsResponseDto.builder()
                .id(edt.getId())
                .nom(edt.getNom())
                .description(edt.getDescription())
                .dateDebut(edt.getDateDebut())
                .dateFin(edt.getDateFin())
                .estActif(edt.getEstActif())
                .type(edt.getType())
                .projetId(edt.getProjet() != null ? edt.getProjet().getProjectID() : null)
                .projetNom(edt.getProjet() != null ? edt.getProjet().getName() : null)
                .nombreSeances(seances.size())
                .seances(seanceDtos)
                .seancesPlannifiees(planifiees)
                .seancesTerminees(terminees)
                .seancesAnnulees(annulees)
                .seancesSansModule(sansModule)
                .build();
    }
}
