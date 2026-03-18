package bouda.med.company.services.habiit_tracker.habitudeservice;

import bouda.med.company.dao.habiit_tracker.CategorieRepository;
import bouda.med.company.dao.habiit_tracker.HabitudeRepository;
import bouda.med.company.dto.habiit_tracker.habitude.HabitudeRequestDto;
import bouda.med.company.dto.habiit_tracker.habitude.HabitudeResponseDto;
import bouda.med.company.models.habiit_tracker.Categorie;
import bouda.med.company.models.habiit_tracker.Habitude;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class HabitudeServiceImpl implements HabitudeService {

    private final HabitudeRepository habitudeRepository;
    private final CategorieRepository categorieRepository;

    @Override
    @Transactional
    public HabitudeResponseDto createHabitude(HabitudeRequestDto request) {
        log.info("Creating new habit: {}", request.getNom());

        Categorie categorie = null;
        if (request.getCategorieId() != null) {
            categorie = categorieRepository.findById(request.getCategorieId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Category not found with id: " + request.getCategorieId()));
        }

        Habitude habitude = Habitude.builder()
                .nom(request.getNom())
                .description(request.getDescription())
                .type(request.getType())
                .objectif(request.getObjectif())
                .unite(request.getUnite())
                .dateCreation(LocalDateTime.now())
                .categorie(categorie)
                .build();

        Habitude savedHabitude = habitudeRepository.save(habitude);
        return mapToDto(savedHabitude);
    }

    @Override
    @Transactional
    public HabitudeResponseDto updateHabitude(Long id, HabitudeRequestDto request) {
        log.info("Updating habit with id: {}", id);

        Habitude habitude = habitudeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Habit not found with id: " + id));

        habitude.setNom(request.getNom());
        habitude.setDescription(request.getDescription());
        habitude.setType(request.getType());
        habitude.setObjectif(request.getObjectif());
        habitude.setUnite(request.getUnite());

        if (request.getCategorieId() != null) {
            if (habitude.getCategorie() == null || !request.getCategorieId().equals(habitude.getCategorie().getId())) {
                Categorie categorie = categorieRepository.findById(request.getCategorieId())
                        .orElseThrow(() -> new IllegalArgumentException(
                                "Category not found with id: " + request.getCategorieId()));
                habitude.setCategorie(categorie);
            }
        } else {
            habitude.setCategorie(null);
        }

        Habitude updatedHabitude = habitudeRepository.save(habitude);
        return mapToDto(updatedHabitude);
    }

    @Override
    @Transactional
    public void deleteHabitude(Long id) {
        log.info("Deleting habit with id: {}", id);
        if (!habitudeRepository.existsById(id)) {
            throw new IllegalArgumentException("Habit not found with id: " + id);
        }
        habitudeRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public HabitudeResponseDto getHabitudeById(Long id) {
        log.info("Fetching habit with id: {}", id);
        Habitude habitude = habitudeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Habit not found with id: " + id));
        return mapToDto(habitude);
    }

    @Override
    @Transactional(readOnly = true)
    public List<HabitudeResponseDto> getAllHabitudes() {
        log.info("Fetching all habits");
        return habitudeRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<HabitudeResponseDto> getHabitudesByCategorieId(Long categorieId) {
        log.info("Fetching habits for category id: {}", categorieId);
        return habitudeRepository.findByCategorieId(categorieId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    private HabitudeResponseDto mapToDto(Habitude habitude) {
        return HabitudeResponseDto.builder()
                .id(habitude.getId())
                .nom(habitude.getNom())
                .description(habitude.getDescription())
                .type(habitude.getType())
                .objectif(habitude.getObjectif())
                .unite(habitude.getUnite())
                .dateCreation(habitude.getDateCreation())
                .categorieId(habitude.getCategorie() != null ? habitude.getCategorie().getId() : null)
                .build();
    }
}
