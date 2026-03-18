package bouda.med.company.managerServices.emploidutemps;

import bouda.med.company.DTO.emploidutemps.CreateSeanceRequestDto;
import bouda.med.company.DTO.emploidutemps.SeanceResponseDto;
import bouda.med.company.dao.ModulesDao;
import bouda.med.company.models.EmploiDuTemps;
import bouda.med.company.models.Modules;
import bouda.med.company.models.Seance;
import bouda.med.company.models.access.ProjectAccessChecker;
import bouda.med.company.repositories.EmploiDuTempsRepository;
import bouda.med.company.repositories.SeanceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class PMSeanceServiceImpl implements PMSeanceService {

    private final SeanceRepository seanceRepository;
    private final EmploiDuTempsRepository emploiDuTempsRepository;
    private final ModulesDao modulesRepository;
    private final ProjectAccessChecker projectAccessChecker;

    private void verifyProjectAccess(String projectId) {
        projectAccessChecker.verifyProjectAccess(projectId);
    }

    private EmploiDuTemps getEmploiDuTempsAndVerifyAccess(String edtId) {
        EmploiDuTemps edt = emploiDuTempsRepository.findById(edtId)
                .orElseThrow(() -> new RuntimeException("Emploi du temps non trouvé: " + edtId));
        if (edt.getProjet() != null) {
            verifyProjectAccess(edt.getProjet().getProjectID());
        } else {
            throw new RuntimeException("Accès refusé. Emploi du temps sans projet.");
        }
        return edt;
    }

    private Seance getSeanceAndVerifyAccess(String seanceId) {
        Seance seance = seanceRepository.findById(seanceId)
                .orElseThrow(() -> new RuntimeException("Séance non trouvée: " + seanceId));
        if (seance.getEmploiDuTemps() != null) {
            getEmploiDuTempsAndVerifyAccess(seance.getEmploiDuTemps().getId());
        } else {
            throw new RuntimeException("Accès refusé. Séance orpheline.");
        }
        return seance;
    }

    @Override
    public SeanceResponseDto ajouterSeance(String emploiDuTempsId, CreateSeanceRequestDto dto) {
        EmploiDuTemps edt = getEmploiDuTempsAndVerifyAccess(emploiDuTempsId);

        if (dto.getHeureDebut() != null && dto.getHeureFin() != null && dto.getHeureDebut().isAfter(dto.getHeureFin())) {
            throw new RuntimeException("L'heure de début ne peut pas être après l'heure de fin");
        }

        Seance seance = Seance.builder()
                .heureDebut(dto.getHeureDebut())
                .heureFin(dto.getHeureFin())
                .jourSemaine(dto.getJourSemaine())
                .dateSeance(dto.getDateSeance())
                .statusSeance(dto.getStatus() != null ? dto.getStatus() : Seance.StatusSeance.PLANIFIEE)
                .typeSeance(dto.getTypeSeance())
                .salle(dto.getSalle())
                .notes(dto.getNotes())
                .emploiDuTemps(edt)
                .build();

        if (dto.getHeureDebut() != null && dto.getHeureFin() != null) {
            seance.setDureeMinutes((int) java.time.Duration.between(dto.getHeureDebut(), dto.getHeureFin()).toMinutes());
        }

        if (dto.getModuleId() != null && !dto.getModuleId().isEmpty()) {
            Modules module = modulesRepository.findById(dto.getModuleId())
                    .orElseThrow(() -> new RuntimeException("Module non trouvé: " + dto.getModuleId()));
            seance.setModule(module);
        }

        Seance savedSeance = seanceRepository.save(seance);
        return mapToDto(savedSeance);
    }

    @Override
    @Transactional(readOnly = true)
    public SeanceResponseDto getSeanceById(String id) {
        Seance seance = getSeanceAndVerifyAccess(id);
        return mapToDto(seance);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SeanceResponseDto> getSeancesParEmploiDuTemps(String emploiDuTempsId) {
        getEmploiDuTempsAndVerifyAccess(emploiDuTempsId);
        return seanceRepository.findByEmploiDuTempsIdOrderByJourSemaineAscHeureDebutAsc(emploiDuTempsId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<SeanceResponseDto> getSeancesParJour(String emploiDuTempsId, Seance.JourSemaine jour) {
        getEmploiDuTempsAndVerifyAccess(emploiDuTempsId);
        return seanceRepository.findByEmploiDuTempsIdAndJourSemaineOrderByHeureDebutAsc(emploiDuTempsId, jour).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<SeanceResponseDto> getSeancesParModule(String moduleId) {
        Modules module = modulesRepository.findById(moduleId)
                .orElseThrow(() -> new RuntimeException("Module non trouvé: " + moduleId));
        verifyProjectAccess(module.getProjet().getProjectID());

        return seanceRepository.findByModuleIdOrderByJourSemaineAscHeureDebutAsc(moduleId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<SeanceResponseDto> getSeancesParType(String emploiDuTempsId, Seance.TypeSeance type) {
        getEmploiDuTempsAndVerifyAccess(emploiDuTempsId);
        return seanceRepository.findByEmploiDuTempsIdOrderByJourSemaineAscHeureDebutAsc(emploiDuTempsId).stream()
                .filter(s -> type.equals(s.getTypeSeance()))
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public SeanceResponseDto updateSeance(String id, CreateSeanceRequestDto dto) {
        Seance seance = getSeanceAndVerifyAccess(id);

        if (dto.getHeureDebut() != null && dto.getHeureFin() != null && dto.getHeureDebut().isAfter(dto.getHeureFin())) {
            throw new RuntimeException("L'heure de début ne peut pas être après l'heure de fin");
        }

        if (dto.getHeureDebut() != null) seance.setHeureDebut(dto.getHeureDebut());
        if (dto.getHeureFin() != null) seance.setHeureFin(dto.getHeureFin());
        if (dto.getJourSemaine() != null) seance.setJourSemaine(dto.getJourSemaine());
        seance.setDateSeance(dto.getDateSeance());
        if (dto.getStatus() != null) seance.setStatusSeance(dto.getStatus());
        if (dto.getTypeSeance() != null) seance.setTypeSeance(dto.getTypeSeance());
        seance.setSalle(dto.getSalle());
        seance.setNotes(dto.getNotes());

        if (seance.getHeureDebut() != null && seance.getHeureFin() != null) {
            seance.setDureeMinutes((int) java.time.Duration.between(seance.getHeureDebut(), seance.getHeureFin()).toMinutes());
        }

        if (dto.getModuleId() != null && !dto.getModuleId().isEmpty()) {
            Modules module = modulesRepository.findById(dto.getModuleId())
                    .orElseThrow(() -> new RuntimeException("Module non trouvé: " + dto.getModuleId()));
            seance.setModule(module);
        } else {
            seance.setModule(null);
        }

        Seance updatedSeance = seanceRepository.save(seance);
        return mapToDto(updatedSeance);
    }

    @Override
    public SeanceResponseDto updateStatusSeance(String id, Seance.StatusSeance nouveauStatus) {
        Seance seance = getSeanceAndVerifyAccess(id);
        seance.setStatusSeance(nouveauStatus);
        return mapToDto(seanceRepository.save(seance));
    }

    @Override
    public SeanceResponseDto assignerModule(String seanceId, String moduleId) {
        Seance seance = getSeanceAndVerifyAccess(seanceId);

        Modules module = modulesRepository.findById(moduleId)
                .orElseThrow(() -> new RuntimeException("Module non trouvé: " + moduleId));

        // Check if module belongs to same project
        if (!module.getProjet().getProjectID().equals(seance.getEmploiDuTemps().getProjet().getProjectID())) {
            throw new RuntimeException("Le module n'appartient pas au même projet que l'emploi du temps.");
        }

        seance.setModule(module);
        return mapToDto(seanceRepository.save(seance));
    }

    @Override
    public void deleteSeance(String id) {
        Seance seance = getSeanceAndVerifyAccess(id);
        seanceRepository.delete(seance);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SeanceResponseDto> detecterConflits(String emploiDuTempsId, Seance.JourSemaine jour, LocalTime heureDebut, LocalTime heureFin) {
        getEmploiDuTempsAndVerifyAccess(emploiDuTempsId);
        return seanceRepository.findSeancesEnConflit(emploiDuTempsId, jour, heureDebut, heureFin).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getStatistiquesSeances(String emploiDuTempsId) {
        getEmploiDuTempsAndVerifyAccess(emploiDuTempsId);
        
        List<Seance> seances = seanceRepository.findByEmploiDuTempsIdOrderByJourSemaineAscHeureDebutAsc(emploiDuTempsId);
        
        Map<String, Long> parStatut = seances.stream()
                .collect(Collectors.groupingBy(s -> s.getStatusSeance().name(), Collectors.counting()));
                
        Map<String, Long> parType = seances.stream()
                .filter(s -> s.getTypeSeance() != null)
                .collect(Collectors.groupingBy(s -> s.getTypeSeance().name(), Collectors.counting()));
                
        Map<String, Long> parJour = seances.stream()
                .collect(Collectors.groupingBy(s -> s.getJourSemaine().name(), Collectors.counting()));

        return Map.of(
            "total", seances.size(),
            "parStatut", parStatut,
            "parType", parType,
            "parJour", parJour,
            "sansModule", seances.stream().filter(s -> s.getModule() == null).count()
        );
    }

    private SeanceResponseDto mapToDto(Seance seance) {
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
                .dureeEnHeures(seance.getDureeEnHeures())
                .moduleId(seance.getModule() != null ? seance.getModule().getId() : null)
                .moduleNom(seance.getModule() != null ? seance.getModule().getName() : null)
                .moduleDescription(seance.getModule() != null ? seance.getModule().getDescription() : null)
                .emploiDuTempsId(seance.getEmploiDuTemps() != null ? seance.getEmploiDuTemps().getId() : null)
                .emploiDuTempsNom(seance.getEmploiDuTemps() != null ? seance.getEmploiDuTemps().getNom() : null)
                .build();
    }
}
