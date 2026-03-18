package bouda.med.company.services.habiit_tracker.jalon_et_serie;

import bouda.med.company.dto.habiit_tracker.jalon_et_serie.JalonEtSerieRequestDto;
import bouda.med.company.dto.habiit_tracker.jalon_et_serie.JalonEtSerieResponseDto;

import java.util.List;

public interface JalonEtSerieService {
    JalonEtSerieResponseDto createJalonEtSerie(JalonEtSerieRequestDto request);

    JalonEtSerieResponseDto updateJalonEtSerie(Long id, JalonEtSerieRequestDto request);

    void deleteJalonEtSerie(Long id);

    JalonEtSerieResponseDto getJalonEtSerieById(Long id);

    JalonEtSerieResponseDto getJalonEtSerieByHabitudeId(Long habitudeId);

    List<JalonEtSerieResponseDto> getAllJalonEtSeries();
}
