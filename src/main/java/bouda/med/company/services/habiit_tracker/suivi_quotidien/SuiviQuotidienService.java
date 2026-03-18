package bouda.med.company.services.habiit_tracker.suivi_quotidien;

import bouda.med.company.dto.habiit_tracker.suivi_quotidien.SuiviQuotidienRequestDto;
import bouda.med.company.dto.habiit_tracker.suivi_quotidien.SuiviQuotidienResponseDto;

import java.time.LocalDate;
import java.util.List;

public interface SuiviQuotidienService {
    SuiviQuotidienResponseDto createSuiviQuotidien(SuiviQuotidienRequestDto request);

    SuiviQuotidienResponseDto updateSuiviQuotidien(Long id, SuiviQuotidienRequestDto request);

    void deleteSuiviQuotidien(Long id);

    SuiviQuotidienResponseDto getSuiviQuotidienById(Long id);

    List<SuiviQuotidienResponseDto> getAllSuivisQuotidiens();

    List<SuiviQuotidienResponseDto> getSuivisQuotidiensByHabitudeId(Long habitudeId);

    SuiviQuotidienResponseDto getSuiviQuotidienByHabitudeIdAndDate(Long habitudeId, LocalDate dateSuivi);
}
