package bouda.med.company.services.Taches;

import bouda.med.company.DTO.tache.AjouterTacheDto;
import bouda.med.company.DTO.tache.TachesResDto;
import bouda.med.company.dao.ChapitreDao;
import bouda.med.company.dao.TachesDao;
import bouda.med.company.exception.EntityNotFoundException;
import bouda.med.company.models.Chapitre;
import bouda.med.company.models.Taches;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TachesServiceImpl implements TachesService {

    private final TachesDao tachesRepository;
    private final ChapitreDao chapitreRepository;

    @Override
    public TachesResDto create(AjouterTacheDto dto) {
        Chapitre chapitre = chapitreRepository.findById(dto.getChapitreId())
                .orElseThrow(() -> new EntityNotFoundException("Chapitre non trouvé"));

        Taches tache = Taches.builder()
                .name(dto.getName())
                .description(dto.getDescription())
                .completed(dto.getCompleted() != null ? dto.getCompleted() : false)
                .chapitre(chapitre)
                .build();

        Taches saved = tachesRepository.save(tache);
        return mapToDto(saved);
    }

    @Override
    public TachesResDto getById(String id) {
        Taches tache = tachesRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Tâche non trouvée"));
        return mapToDto(tache);
    }

    @Override
    public List<TachesResDto> getAll() {
        return tachesRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<TachesResDto> getByChapitre(String chapitreId) {
        return tachesRepository.findByChapitreId(chapitreId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public TachesResDto update(String id,AjouterTacheDto dto) {
        Taches tache = tachesRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Tâche non trouvée"));

        if (dto.getName() != null) tache.setName(dto.getName());
        if (dto.getDescription() != null) tache.setDescription(dto.getDescription());
        if (dto.getCompleted() != null) tache.setCompleted(dto.getCompleted());

        Taches updated = tachesRepository.save(tache);
        return mapToDto(updated);
    }

    @Override
    public void delete(String id) {
        if (!tachesRepository.existsById(id)) {
            throw new EntityNotFoundException("Tâche non trouvée");
        }
        tachesRepository.deleteById(id);
    }

    private TachesResDto mapToDto(Taches tache) {
        return TachesResDto.builder()
                .id(tache.getId())
                .name(tache.getName())
                .description(tache.getDescription())
                .completed(tache.getCompleted())
                .chapitreId(tache.getChapitre() != null ? tache.getChapitre().getId() : null)
                .build();
    }

    
}