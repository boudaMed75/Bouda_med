package bouda.med.company.encadrantsServices.planing.seancesuivi;

import bouda.med.company.dao.SuiviSeanceDao;
import bouda.med.company.encadrantsServices.planing.seancesuivi.dto.CreateSuiviSeanceDto;
import bouda.med.company.encadrantsServices.planing.seancesuivi.dto.SuiviSeanceResponseDto;
import bouda.med.company.encadrantsServices.planing.seancesuivi.dto.UpdateSuiviSeanceDto;
import bouda.med.company.exception.EntityNotFoundException;
import bouda.med.company.models.Seance;
import bouda.med.company.repositories.SeanceRepository;
import bouda.med.company.models.SuiviSeance;
import bouda.med.company.encadrantsServices.planing.seancesuivi.dto.SeanceSansSuiviDto;
import bouda.med.company.encadrantsServices.planing.seancesuivi.dto.SemaineSuiviDto;
import bouda.med.company.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.ArrayList;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class EncadrantSuiviSeanceServiceImpl implements EncadrantSuiviSeanceService {

    private final SuiviSeanceDao suiviSeanceDao;
    private final SeanceRepository seanceRepository;
    private final SecurityUtils securityUtils;

    @Override
    @Transactional
    public SuiviSeanceResponseDto createSuiviSeance(CreateSuiviSeanceDto createDto) {
        log.info("Création d'un nouveau suivi pour la séance planifiée ID: {}", createDto.getSeancePlanifieeId());

        Seance seancePlanifiee = seanceRepository.findById(createDto.getSeancePlanifieeId())
                .orElseThrow(() -> new EntityNotFoundException("Séance planifiée non trouvée avec l'ID: " + createDto.getSeancePlanifieeId()));
        
        validateEncadrantAccess(seancePlanifiee);

        // Contrainte 1: Calendrier du module
        if (seancePlanifiee.getModule() != null) {
            Date moduleStartDate = seancePlanifiee.getModule().getStart_date();
            Date moduleEndDate = seancePlanifiee.getModule().getEnd_date();
            Date seanceDate = seancePlanifiee.getDateSeance();

            if (seanceDate != null && moduleStartDate != null && moduleEndDate != null) {
                if (seanceDate.before(moduleStartDate) || seanceDate.after(moduleEndDate)) {
                    throw new IllegalStateException("La séance n'est pas comprise dans la période de validité du module.");
                }
            }
        }

        validateTimeWindow(seancePlanifiee);

        SuiviSeance seanceDeRemplacement = null;
        if (createDto.getSeanceDeRemplacementId() != null && !createDto.getSeanceDeRemplacementId().isEmpty()) {
            seanceDeRemplacement = suiviSeanceDao.findById(createDto.getSeanceDeRemplacementId())
                    .orElseThrow(() -> new EntityNotFoundException("Suivi de remplacement non trouvé avec l'ID: " + createDto.getSeanceDeRemplacementId()));
        }

        SuiviSeance suiviSeance = SuiviSeance.builder()
                .numeroSemaine(createDto.getNumeroSemaine())
                .dateReelle(createDto.getDateReelle())
                .statusReel(createDto.getStatusReel())
                .motifAnnulationOuReport(createDto.getMotifAnnulationOuReport())
                .seancePlanifiee(seancePlanifiee)
                .seanceDeRemplacement(seanceDeRemplacement)
                .build();

        SuiviSeance savedSuiviSeance = suiviSeanceDao.save(suiviSeance);
        
        log.info("Suivi de séance créé avec succès avec l'ID: {}", savedSuiviSeance.getId());
        return mapToResponseDto(savedSuiviSeance);
    }

    @Override
    @Transactional
    public SuiviSeanceResponseDto updateSuiviSeance(String suiviId, UpdateSuiviSeanceDto updateDto) {
        log.info("Mise à jour du suivi de séance ID: {}", suiviId);

        SuiviSeance suiviSeance = suiviSeanceDao.findById(suiviId)
                .orElseThrow(() -> new EntityNotFoundException("Suivi de séance non trouvé avec l'ID: " + suiviId));
                
        Seance seancePlanifiee = suiviSeance.getSeancePlanifiee();
        if (seancePlanifiee == null) {
            throw new IllegalStateException("Le suivi n'est associé à aucune séance planifiée.");
        }
        
        validateEncadrantAccess(seancePlanifiee);
        validateTimeWindow(seancePlanifiee);
        
        if (updateDto.getNumeroSemaine() != null) {
            suiviSeance.setNumeroSemaine(updateDto.getNumeroSemaine());
        }
        if (updateDto.getDateReelle() != null) {
            suiviSeance.setDateReelle(updateDto.getDateReelle());
        }
        if (updateDto.getStatusReel() != null) {
            suiviSeance.setStatusReel(updateDto.getStatusReel());
        }
        if (updateDto.getMotifAnnulationOuReport() != null) {
            suiviSeance.setMotifAnnulationOuReport(updateDto.getMotifAnnulationOuReport());
        }
        if (updateDto.getSeanceDeRemplacementId() != null) {
            if (updateDto.getSeanceDeRemplacementId().isEmpty()) {
                suiviSeance.setSeanceDeRemplacement(null);
            } else {
                SuiviSeance seanceDeRemplacement = suiviSeanceDao.findById(updateDto.getSeanceDeRemplacementId())
                        .orElseThrow(() -> new EntityNotFoundException("Suivi de remplacement non trouvé avec l'ID: " + updateDto.getSeanceDeRemplacementId()));
                suiviSeance.setSeanceDeRemplacement(seanceDeRemplacement);
            }
        }

        SuiviSeance updatedSuiviSeance = suiviSeanceDao.save(suiviSeance);
        
        log.info("Suivi de séance mis à jour avec succès avec l'ID: {}", updatedSuiviSeance.getId());
        return mapToResponseDto(updatedSuiviSeance);
    }

    @Override
    public SuiviSeanceResponseDto getSuiviSeanceById(String suiviId) {
        log.info("Récupération du suivi de séance ID: {}", suiviId);

        SuiviSeance suiviSeance = suiviSeanceDao.findById(suiviId)
                .orElseThrow(() -> new EntityNotFoundException("Suivi de séance non trouvé avec l'ID: " + suiviId));
                
        if (suiviSeance.getSeancePlanifiee() != null) {
            validateEncadrantAccess(suiviSeance.getSeancePlanifiee());
        }

        return mapToResponseDto(suiviSeance);
    }

    @Override
    public List<SemaineSuiviDto> getSuiviSeancesBySeancePlanifiee(String seancePlanifieeId) {
        log.info("Récupération des suivis par semaine pour la séance planifiée ID: {}", seancePlanifieeId);

        Seance seance = seanceRepository.findById(seancePlanifieeId)
                .orElseThrow(() -> new EntityNotFoundException("Séance planifiée non trouvée avec l'ID: " + seancePlanifieeId));

        validateEncadrantAccess(seance);

        if (seance.getModule() == null || seance.getModule().getStart_date() == null || seance.getModule().getEnd_date() == null) {
            throw new IllegalStateException("Le module ou ses dates de début et de fin ne sont pas définis.");
        }

        LocalDate moduleStart = seance.getModule().getStart_date().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate moduleEnd = seance.getModule().getEnd_date().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        
        LocalDate today = LocalDate.now();
        LocalDate limitDate = moduleEnd.isBefore(today) ? moduleEnd : today;

        List<SemaineSuiviDto> result = new ArrayList<>();
        LocalDate currentWeekStart = moduleStart;
        int weekNumber = 1;
        
        while (!currentWeekStart.isAfter(limitDate)) {
            LocalDate currentWeekEnd = currentWeekStart.plusDays(6);
            if (currentWeekEnd.isAfter(moduleEnd)) {
                currentWeekEnd = moduleEnd;
            }

            final int searchWeek = weekNumber;
            
            SuiviSeanceResponseDto suiviTrouve = seance.getSuivis().stream()
                    .filter(suivi -> suivi.getNumeroSemaine() != null && suivi.getNumeroSemaine() == searchWeek)
                    .findFirst()
                    .map(this::mapToResponseDto)
                    .orElse(null);

            result.add(SemaineSuiviDto.builder()
                    .numeroSemaine(weekNumber)
                    .dateDebutSemaine(currentWeekStart)
                    .dateFinSemaine(currentWeekEnd)
                    .hasSuivi(suiviTrouve != null)
                    .suivi(suiviTrouve)
                    .build());

            currentWeekStart = currentWeekStart.plusWeeks(1);
            weekNumber++;
        }

        return result;
    }

    @Override
    @Transactional
    public void deleteSuiviSeance(String suiviId) {
        log.info("Suppression du suivi de séance ID: {}", suiviId);

        SuiviSeance suiviSeance = suiviSeanceDao.findById(suiviId)
                .orElseThrow(() -> new EntityNotFoundException("Suivi de séance non trouvé avec l'ID: " + suiviId));
        
        Seance seancePlanifiee = suiviSeance.getSeancePlanifiee();
        if (seancePlanifiee == null) {
            throw new IllegalStateException("Le suivi n'est associé à aucune séance planifiée.");
        }
        
        validateEncadrantAccess(seancePlanifiee);
        validateTimeWindow(seancePlanifiee);

        suiviSeanceDao.delete(suiviSeance);
        log.info("Suivi de séance supprimé avec succès avec l'ID: {}", suiviId);
    }

    @Override
    public List<SeanceSansSuiviDto> getSeancesSansSuivi(String projetId) {
        log.info("Récupération des séances passées sans suivi pour le projet ID: {}", projetId);
        
        List<Seance> allSeances = seanceRepository.findAll(); 
        LocalDateTime now = LocalDateTime.now();
        String currentUserId = securityUtils.getCurrentUserIdOrThrow();

        return allSeances.stream()
                .filter(s -> s.getModule() != null && s.getModule().getEncadrant() != null 
                             && s.getModule().getEncadrant().getId().equals(currentUserId))
                .filter(s -> {
                    if (projetId != null && s.getModule() != null && s.getModule().getProjet() != null) {
                        return s.getModule().getProjet().getProjectID().equals(projetId);
                    }
                    return true;
                })
                .filter(s -> {
                    if (s.getDateSeance() == null || s.getHeureFin() == null) return false;
                    
                    LocalDate seanceDate = s.getDateSeance().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
                    LocalDateTime seanceEndDateTime = LocalDateTime.of(seanceDate, s.getHeureFin());
                    
                    return seanceEndDateTime.isBefore(now);
                })
                .filter(s -> s.getSuivis() == null || s.getSuivis().isEmpty()) 
                .map(s -> SeanceSansSuiviDto.builder()
                        .seanceId(s.getId())
                        .dateSeance(s.getDateSeance())
                        .heureDebut(s.getHeureDebut())
                        .heureFin(s.getHeureFin())
                        .moduleName(s.getModule() != null ? s.getModule().getName() : "N/A")
                        .build())
                .collect(Collectors.toList());
    }

    private SuiviSeanceResponseDto mapToResponseDto(SuiviSeance suiviSeance) {
        return SuiviSeanceResponseDto.builder()
                .id(suiviSeance.getId())
                .numeroSemaine(suiviSeance.getNumeroSemaine())
                .dateReelle(suiviSeance.getDateReelle())
                .statusReel(suiviSeance.getStatusReel())
                .motifAnnulationOuReport(suiviSeance.getMotifAnnulationOuReport())
                .seancePlanifieeId(suiviSeance.getSeancePlanifiee() != null ? suiviSeance.getSeancePlanifiee().getId() : null)
                .seanceDeRemplacementId(suiviSeance.getSeanceDeRemplacement() != null ? suiviSeance.getSeanceDeRemplacement().getId() : null)
                .createdAt(suiviSeance.getCreatedDate())
                .updatedAt(suiviSeance.getModifiedDate())
                .build();
    }
    
    // --- Méthodes de validation privées ---

    private void validateEncadrantAccess(Seance seance) {
        String currentUserId = securityUtils.getCurrentUserIdOrThrow();
        if (seance.getModule() == null || seance.getModule().getEncadrant() == null) {
            throw new AccessDeniedException("Le module de cette séance n'a pas d'encadrant défini.");
        }
        if (!seance.getModule().getEncadrant().getId().equals(currentUserId)) {
            throw new AccessDeniedException("Vous n'êtes pas autorisé à accéder aux suivis de cette séance. Vous devez être l'encadrant du module.");
        }
    }

    private void validateTimeWindow(Seance seancePlanifiee) {
        Date seanceDate = seancePlanifiee.getDateSeance();
        LocalTime heureDebut = seancePlanifiee.getHeureDebut();

        if (seanceDate != null && heureDebut != null) {
            LocalDate localSeanceDate = seanceDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            LocalDateTime seanceStartDateTime = LocalDateTime.of(localSeanceDate, heureDebut);
            LocalDateTime endOfDay = LocalDateTime.of(localSeanceDate, LocalTime.MAX);
            LocalDateTime now = LocalDateTime.now();

            if (now.isBefore(seanceStartDateTime)) {
                throw new IllegalStateException("L'opération ne peut pas être effectuée avant l'heure de début exacte de la séance.");
            }
            if (now.isAfter(endOfDay)) {
                throw new IllegalStateException("La fenêtre de modification pour cette séance est définitivement fermée.");
            }
        } else {
            throw new IllegalStateException("Les données de date ou d'heure de début de la séance sont manquantes.");
        }
    }
}
