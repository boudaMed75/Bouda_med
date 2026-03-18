package bouda.med.company.services.habiit_tracker.jalon_et_serie;

import bouda.med.company.dao.habiit_tracker.HabitudeRepository;
import bouda.med.company.dao.habiit_tracker.JalonEtSerieRepository;
import bouda.med.company.dto.habiit_tracker.jalon_et_serie.JalonEtSerieRequestDto;
import bouda.med.company.dto.habiit_tracker.jalon_et_serie.JalonEtSerieResponseDto;
import bouda.med.company.models.habiit_tracker.Habitude;
import bouda.med.company.models.habiit_tracker.JalonEtSerie;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class JalonEtSerieServiceImpl implements JalonEtSerieService {

    private final JalonEtSerieRepository jalonEtSerieRepository;
    private final HabitudeRepository habitudeRepository;

    @Override
    @Transactional
    public JalonEtSerieResponseDto createJalonEtSerie(JalonEtSerieRequestDto request) {
        log.info("Creating JalonEtSerie for habit id: {}", request.getHabitudeId());

        Habitude habitude = habitudeRepository.findById(request.getHabitudeId())
                .orElseThrow(() -> new IllegalArgumentException("Habit not found with id: " + request.getHabitudeId()));

        if (jalonEtSerieRepository.findByHabitudeId(request.getHabitudeId()).isPresent()) {
            throw new IllegalArgumentException("JalonEtSerie already exists for habit id: " + request.getHabitudeId());
        }

        JalonEtSerie jalonEtSerie = JalonEtSerie.builder()
                .serieActuelle(request.getSerieActuelle() != null ? request.getSerieActuelle() : 0)
                .meilleureSerie(request.getMeilleureSerie() != null ? request.getMeilleureSerie() : 0)
                .dateDerniereValidation(request.getDateDerniereValidation())
                .habitude(habitude)
                .build();

        JalonEtSerie savedJalonEtSerie = jalonEtSerieRepository.save(jalonEtSerie);
        return mapToDto(savedJalonEtSerie);
    }

    @Override
    @Transactional
    public JalonEtSerieResponseDto updateJalonEtSerie(Long id, JalonEtSerieRequestDto request) {
        log.info("Updating JalonEtSerie with id: {}", id);

        JalonEtSerie jalonEtSerie = jalonEtSerieRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("JalonEtSerie not found with id: " + id));

        if (request.getSerieActuelle() != null)
            jalonEtSerie.setSerieActuelle(request.getSerieActuelle());
        if (request.getMeilleureSerie() != null)
            jalonEtSerie.setMeilleureSerie(request.getMeilleureSerie());
        if (request.getDateDerniereValidation() != null)
            jalonEtSerie.setDateDerniereValidation(request.getDateDerniereValidation());

        if (request.getHabitudeId() != null && !request.getHabitudeId().equals(jalonEtSerie.getHabitude().getId())) {
            Habitude habitude = habitudeRepository.findById(request.getHabitudeId())
                    .orElseThrow(
                            () -> new IllegalArgumentException("Habit not found with id: " + request.getHabitudeId()));

            if (jalonEtSerieRepository.findByHabitudeId(request.getHabitudeId()).isPresent()) {
                throw new IllegalArgumentException(
                        "JalonEtSerie already exists for habit id: " + request.getHabitudeId());
            }
            jalonEtSerie.setHabitude(habitude);
        }

        JalonEtSerie updatedJalonEtSerie = jalonEtSerieRepository.save(jalonEtSerie);
        return mapToDto(updatedJalonEtSerie);
    }

    @Override
    @Transactional
    public void deleteJalonEtSerie(Long id) {
        log.info("Deleting JalonEtSerie with id: {}", id);
        if (!jalonEtSerieRepository.existsById(id)) {
            throw new IllegalArgumentException("JalonEtSerie not found with id: " + id);
        }
        jalonEtSerieRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public JalonEtSerieResponseDto getJalonEtSerieById(Long id) {
        log.info("Fetching JalonEtSerie with id: {}", id);
        JalonEtSerie jalonEtSerie = jalonEtSerieRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("JalonEtSerie not found with id: " + id));
        return mapToDto(jalonEtSerie);
    }

    @Override
    @Transactional(readOnly = true)
    public JalonEtSerieResponseDto getJalonEtSerieByHabitudeId(Long habitudeId) {
        log.info("Fetching JalonEtSerie for habit id: {}", habitudeId);
        JalonEtSerie jalonEtSerie = jalonEtSerieRepository.findByHabitudeId(habitudeId)
                .orElseThrow(() -> new IllegalArgumentException("JalonEtSerie not found for habit id: " + habitudeId));
        return mapToDto(jalonEtSerie);
    }

    @Override
    @Transactional(readOnly = true)
    public List<JalonEtSerieResponseDto> getAllJalonEtSeries() {
        log.info("Fetching all JalonEtSeries");
        return jalonEtSerieRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    private JalonEtSerieResponseDto mapToDto(JalonEtSerie jalonEtSerie) {
        return JalonEtSerieResponseDto.builder()
                .id(jalonEtSerie.getId())
                .serieActuelle(jalonEtSerie.getSerieActuelle())
                .meilleureSerie(jalonEtSerie.getMeilleureSerie())
                .dateDerniereValidation(jalonEtSerie.getDateDerniereValidation())
                .habitudeId(jalonEtSerie.getHabitude().getId())
                .build();
    }
}
