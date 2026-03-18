package bouda.med.company.services.habiit_tracker.planification;

import bouda.med.company.dto.habiit_tracker.planification.PlanificationRequestDto;
import bouda.med.company.dto.habiit_tracker.planification.PlanificationResponseDto;

import java.util.List;

public interface PlanificationService {
    PlanificationResponseDto createPlanification(PlanificationRequestDto request);

    PlanificationResponseDto updatePlanification(Long id, PlanificationRequestDto request);

    void deletePlanification(Long id);

    PlanificationResponseDto getPlanificationById(Long id);

    PlanificationResponseDto getPlanificationByHabitudeId(Long habitudeId);

    List<PlanificationResponseDto> getAllPlanifications();
}
