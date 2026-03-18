package bouda.med.company.services.habiit_tracker.metrique_detaillee;

import bouda.med.company.dao.habiit_tracker.MetriqueDetailleeRepository;
import bouda.med.company.dao.habiit_tracker.SuiviQuotidienRepository;
import bouda.med.company.dto.habiit_tracker.metrique_detaillee.MetriqueDetailleeRequestDto;
import bouda.med.company.dto.habiit_tracker.metrique_detaillee.MetriqueDetailleeResponseDto;
import bouda.med.company.models.habiit_tracker.MetriqueDetaillee;
import bouda.med.company.models.habiit_tracker.SuiviQuotidien;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class MetriqueDetailleeServiceImpl implements MetriqueDetailleeService {

    private final MetriqueDetailleeRepository metriqueDetailleeRepository;
    private final SuiviQuotidienRepository suiviQuotidienRepository;

    @Override
    @Transactional
    public MetriqueDetailleeResponseDto createMetriqueDetaillee(MetriqueDetailleeRequestDto request) {
        log.info("Creating detailed metric for daily tracking id: {}", request.getSuiviQuotidienId());

        SuiviQuotidien suiviQuotidien = suiviQuotidienRepository.findById(request.getSuiviQuotidienId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Daily tracking not found with id: " + request.getSuiviQuotidienId()));

        MetriqueDetaillee metriqueDetaillee = MetriqueDetaillee.builder()
                .cle(request.getCle())
                .valeur(request.getValeur())
                .unite(request.getUnite())
                .suiviQuotidien(suiviQuotidien)
                .build();

        MetriqueDetaillee savedMetrique = metriqueDetailleeRepository.save(metriqueDetaillee);
        return mapToDto(savedMetrique);
    }

    @Override
    @Transactional
    public MetriqueDetailleeResponseDto updateMetriqueDetaillee(Long id, MetriqueDetailleeRequestDto request) {
        log.info("Updating detailed metric with id: {}", id);

        MetriqueDetaillee metriqueDetaillee = metriqueDetailleeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Detailed metric not found with id: " + id));

        metriqueDetaillee.setCle(request.getCle());
        metriqueDetaillee.setValeur(request.getValeur());
        metriqueDetaillee.setUnite(request.getUnite());

        if (request.getSuiviQuotidienId() != null
                && !request.getSuiviQuotidienId().equals(metriqueDetaillee.getSuiviQuotidien().getId())) {
            SuiviQuotidien suiviQuotidien = suiviQuotidienRepository.findById(request.getSuiviQuotidienId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Daily tracking not found with id: " + request.getSuiviQuotidienId()));
            metriqueDetaillee.setSuiviQuotidien(suiviQuotidien);
        }

        MetriqueDetaillee updatedMetrique = metriqueDetailleeRepository.save(metriqueDetaillee);
        return mapToDto(updatedMetrique);
    }

    @Override
    @Transactional
    public void deleteMetriqueDetaillee(Long id) {
        log.info("Deleting detailed metric with id: {}", id);
        if (!metriqueDetailleeRepository.existsById(id)) {
            throw new IllegalArgumentException("Detailed metric not found with id: " + id);
        }
        metriqueDetailleeRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public MetriqueDetailleeResponseDto getMetriqueDetailleeById(Long id) {
        log.info("Fetching detailed metric with id: {}", id);
        MetriqueDetaillee metriqueDetaillee = metriqueDetailleeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Detailed metric not found with id: " + id));
        return mapToDto(metriqueDetaillee);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MetriqueDetailleeResponseDto> getAllMetriquesDetaillees() {
        log.info("Fetching all detailed metrics");
        return metriqueDetailleeRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<MetriqueDetailleeResponseDto> getMetriquesDetailleesBySuiviQuotidienId(Long suiviQuotidienId) {
        log.info("Fetching detailed metrics for daily tracking id: {}", suiviQuotidienId);
        return metriqueDetailleeRepository.findBySuiviQuotidienId(suiviQuotidienId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    private MetriqueDetailleeResponseDto mapToDto(MetriqueDetaillee metriqueDetaillee) {
        return MetriqueDetailleeResponseDto.builder()
                .id(metriqueDetaillee.getId())
                .cle(metriqueDetaillee.getCle())
                .valeur(metriqueDetaillee.getValeur())
                .unite(metriqueDetaillee.getUnite())
                .suiviQuotidienId(metriqueDetaillee.getSuiviQuotidien().getId())
                .build();
    }
}
