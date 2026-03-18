package bouda.med.company.services.habiit_tracker.planification;

import bouda.med.company.dao.habiit_tracker.HabitudeRepository;
import bouda.med.company.dao.habiit_tracker.PlanificationRepository;
import bouda.med.company.dto.habiit_tracker.planification.PlanificationRequestDto;
import bouda.med.company.dto.habiit_tracker.planification.PlanificationResponseDto;
import bouda.med.company.models.habiit_tracker.Habitude;
import bouda.med.company.models.habiit_tracker.Planification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PlanificationServiceImpl implements PlanificationService {

    private final PlanificationRepository planificationRepository;
    private final HabitudeRepository habitudeRepository;

    @Override
    @Transactional
    public PlanificationResponseDto createPlanification(PlanificationRequestDto request) {
        log.info("Creating planning for habit id: {}", request.getHabitudeId());

        Habitude habitude = habitudeRepository.findById(request.getHabitudeId())
                .orElseThrow(() -> new IllegalArgumentException("Habit not found with id: " + request.getHabitudeId()));

        // Check if planification already exists for this habit
        if (planificationRepository.findByHabitudeId(request.getHabitudeId()).isPresent()) {
            throw new IllegalArgumentException("Planning already exists for habit id: " + request.getHabitudeId());
        }

        Planification planification = Planification.builder()
                .heureRappel(request.getHeureRappel())
                .heureCible(request.getHeureCible())
                .estQuotidien(request.getEstQuotidien() != null ? request.getEstQuotidien() : true)
                .joursActifs(request.getJoursActifs())
                .habitude(habitude)
                .build();

        Planification savedPlanification = planificationRepository.save(planification);
        return mapToDto(savedPlanification);
    }

    @Override
    @Transactional
    public PlanificationResponseDto updatePlanification(Long id, PlanificationRequestDto request) {
        log.info("Updating planning with id: {}", id);

        Planification planification = planificationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Planning not found with id: " + id));

        planification.setHeureRappel(request.getHeureRappel());
        planification.setHeureCible(request.getHeureCible());
        if (request.getEstQuotidien() != null) {
            planification.setEstQuotidien(request.getEstQuotidien());
        }
        planification.setJoursActifs(request.getJoursActifs());

        // Update habitude if changed, though typically 1-to-1 is stable
        if (request.getHabitudeId() != null && !request.getHabitudeId().equals(planification.getHabitude().getId())) {
            Habitude habitude = habitudeRepository.findById(request.getHabitudeId())
                    .orElseThrow(
                            () -> new IllegalArgumentException("Habit not found with id: " + request.getHabitudeId()));
            // check if new habit already has planning
            if (planificationRepository.findByHabitudeId(request.getHabitudeId()).isPresent()) {
                throw new IllegalArgumentException("Planning already exists for habit id: " + request.getHabitudeId());
            }
            planification.setHabitude(habitude);
        }

        Planification updatedPlanification = planificationRepository.save(planification);
        return mapToDto(updatedPlanification);
    }

    @Override
    @Transactional
    public void deletePlanification(Long id) {
        log.info("Deleting planning with id: {}", id);
        if (!planificationRepository.existsById(id)) {
            throw new IllegalArgumentException("Planning not found with id: " + id);
        }
        planificationRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public PlanificationResponseDto getPlanificationById(Long id) {
        log.info("Fetching planning with id: {}", id);
        Planification planification = planificationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Planning not found with id: " + id));
        return mapToDto(planification);
    }

    @Override
    @Transactional(readOnly = true)
    public PlanificationResponseDto getPlanificationByHabitudeId(Long habitudeId) {
        log.info("Fetching planning for habit id: {}", habitudeId);
        Planification planification = planificationRepository.findByHabitudeId(habitudeId)
                .orElseThrow(() -> new IllegalArgumentException("Planning not found for habit id: " + habitudeId));
        return mapToDto(planification);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PlanificationResponseDto> getAllPlanifications() {
        log.info("Fetching all plannings");
        return planificationRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    private PlanificationResponseDto mapToDto(Planification planification) {
        return PlanificationResponseDto.builder()
                .id(planification.getId())
                .heureRappel(planification.getHeureRappel())
                .heureCible(planification.getHeureCible())
                .estQuotidien(planification.getEstQuotidien())
                .joursActifs(planification.getJoursActifs())
                .habitudeId(planification.getHabitude().getId())
                .build();
    }
}
