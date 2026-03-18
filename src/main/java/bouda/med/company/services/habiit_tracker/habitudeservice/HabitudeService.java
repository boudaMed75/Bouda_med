package bouda.med.company.services.habiit_tracker.habitudeservice;

import bouda.med.company.dto.habiit_tracker.habitude.HabitudeRequestDto;
import bouda.med.company.dto.habiit_tracker.habitude.HabitudeResponseDto;

import java.util.List;

public interface HabitudeService {
    HabitudeResponseDto createHabitude(HabitudeRequestDto request);

    HabitudeResponseDto updateHabitude(Long id, HabitudeRequestDto request);

    void deleteHabitude(Long id);

    HabitudeResponseDto getHabitudeById(Long id);

    List<HabitudeResponseDto> getAllHabitudes();

    List<HabitudeResponseDto> getHabitudesByCategorieId(Long categorieId);
}
