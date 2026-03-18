package bouda.med.company.services.habiit_tracker.suivi_quotidien;

import bouda.med.company.dao.habiit_tracker.HabitudeRepository;
import bouda.med.company.dao.habiit_tracker.SuiviQuotidienRepository;
import bouda.med.company.dto.habiit_tracker.suivi_quotidien.SuiviQuotidienRequestDto;
import bouda.med.company.dto.habiit_tracker.suivi_quotidien.SuiviQuotidienResponseDto;
import bouda.med.company.models.habiit_tracker.Habitude;
import bouda.med.company.models.habiit_tracker.SuiviQuotidien;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class SuiviQuotidienServiceImpl implements SuiviQuotidienService {

    private final SuiviQuotidienRepository suiviQuotidienRepository;
    private final HabitudeRepository habitudeRepository;

    @Override
    @Transactional
    public SuiviQuotidienResponseDto createSuiviQuotidien(SuiviQuotidienRequestDto request) {
        log.info("Creating daily tracking for habit id: {} on date: {}", request.getHabitudeId(),
                request.getDateSuivi());

        Habitude habitude = habitudeRepository.findById(request.getHabitudeId())
                .orElseThrow(() -> new IllegalArgumentException("Habit not found with id: " + request.getHabitudeId()));

        if (suiviQuotidienRepository.existsByHabitudeIdAndDateSuivi(request.getHabitudeId(), request.getDateSuivi())) {
            throw new IllegalArgumentException("Daily tracking already exists for habit id: " + request.getHabitudeId()
                    + " on date: " + request.getDateSuivi());
        }

        SuiviQuotidien suiviQuotidien = SuiviQuotidien.builder()
                .dateSuivi(request.getDateSuivi())
                .valeurAtteinte(request.getValeurAtteinte())
                .estComplete(request.getEstComplete() != null ? request.getEstComplete() : false)
                .notes(request.getNotes())
                .dateEnregistrement(LocalDateTime.now())
                .habitude(habitude)
                .build();

        SuiviQuotidien savedSuivi = suiviQuotidienRepository.save(suiviQuotidien);
        return mapToDto(savedSuivi);
    }

    @Override
    @Transactional
    public SuiviQuotidienResponseDto updateSuiviQuotidien(Long id, SuiviQuotidienRequestDto request) {
        log.info("Updating daily tracking with id: {}", id);

        SuiviQuotidien suiviQuotidien = suiviQuotidienRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Daily tracking not found with id: " + id));

        // Date update check uniqueness if changed
        if (request.getDateSuivi() != null && !request.getDateSuivi().equals(suiviQuotidien.getDateSuivi())) {
            if (suiviQuotidienRepository.existsByHabitudeIdAndDateSuivi(suiviQuotidien.getHabitude().getId(),
                    request.getDateSuivi())) {
                throw new IllegalArgumentException(
                        "Daily tracking already exists for this habit on date: " + request.getDateSuivi());
            }
            suiviQuotidien.setDateSuivi(request.getDateSuivi());
        }

        if (request.getValeurAtteinte() != null)
            suiviQuotidien.setValeurAtteinte(request.getValeurAtteinte());
        if (request.getEstComplete() != null)
            suiviQuotidien.setEstComplete(request.getEstComplete());
        if (request.getNotes() != null)
            suiviQuotidien.setNotes(request.getNotes());

        if (request.getHabitudeId() != null && !request.getHabitudeId().equals(suiviQuotidien.getHabitude().getId())) {
            Habitude habitude = habitudeRepository.findById(request.getHabitudeId())
                    .orElseThrow(
                            () -> new IllegalArgumentException("Habit not found with id: " + request.getHabitudeId()));
            // uniqueness check for new habit and date
            if (suiviQuotidienRepository.existsByHabitudeIdAndDateSuivi(request.getHabitudeId(),
                    suiviQuotidien.getDateSuivi())) {
                throw new IllegalArgumentException(
                        "Daily tracking already exists for new habit on date: " + suiviQuotidien.getDateSuivi());
            }
            suiviQuotidien.setHabitude(habitude);
        }

        SuiviQuotidien updatedSuivi = suiviQuotidienRepository.save(suiviQuotidien);
        return mapToDto(updatedSuivi);
    }

    @Override
    @Transactional
    public void deleteSuiviQuotidien(Long id) {
        log.info("Deleting daily tracking with id: {}", id);
        if (!suiviQuotidienRepository.existsById(id)) {
            throw new IllegalArgumentException("Daily tracking not found with id: " + id);
        }
        suiviQuotidienRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public SuiviQuotidienResponseDto getSuiviQuotidienById(Long id) {
        log.info("Fetching daily tracking with id: {}", id);
        SuiviQuotidien suiviQuotidien = suiviQuotidienRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Daily tracking not found with id: " + id));
        return mapToDto(suiviQuotidien);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SuiviQuotidienResponseDto> getAllSuivisQuotidiens() {
        log.info("Fetching all daily trackings");
        return suiviQuotidienRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<SuiviQuotidienResponseDto> getSuivisQuotidiensByHabitudeId(Long habitudeId) {
        log.info("Fetching daily trackings for habit id: {}", habitudeId);
        return suiviQuotidienRepository.findByHabitudeId(habitudeId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public SuiviQuotidienResponseDto getSuiviQuotidienByHabitudeIdAndDate(Long habitudeId, LocalDate dateSuivi) {
        log.info("Fetching daily tracking for habit id: {} and date: {}", habitudeId, dateSuivi);
        SuiviQuotidien suiviQuotidien = suiviQuotidienRepository.findByHabitudeIdAndDateSuivi(habitudeId, dateSuivi)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Daily tracking not found for habit id: " + habitudeId + " on date: " + dateSuivi));
        return mapToDto(suiviQuotidien);
    }

    private SuiviQuotidienResponseDto mapToDto(SuiviQuotidien suiviQuotidien) {
        return SuiviQuotidienResponseDto.builder()
                .id(suiviQuotidien.getId())
                .dateSuivi(suiviQuotidien.getDateSuivi())
                .valeurAtteinte(suiviQuotidien.getValeurAtteinte())
                .estComplete(suiviQuotidien.getEstComplete())
                .notes(suiviQuotidien.getNotes())
                .dateEnregistrement(suiviQuotidien.getDateEnregistrement())
                .habitudeId(suiviQuotidien.getHabitude().getId())
                .build();
    }
}
