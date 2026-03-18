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
import org.springframework.transaction.annotation.Transactional; // Import nécessaire pour createMultiple

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TachesServiceImpl implements TachesService { // Assumer l'existence de l'interface TachesService

    private final TachesDao tachesRepository;
    private final ChapitreDao chapitreRepository;

    // ------------------------------------------------------------------
    // NOUVELLE MÉTHODE : Retourne le dernier ordre de tâche
    // ------------------------------------------------------------------
    /**
     * Retourne le dernier index (tacheOrder) utilisé pour un chapitre donné.
     * 
     * @param chapitreId ID du chapitre
     * @return Le dernier ordre trouvé, ou 0 si aucune tâche n'existe.
     */
    @Override
    public int getLastTacheOrder(String chapitreId) {
        // Supposons que TachesDao a une méthode pour trouver la tâche avec l'ordre max
        // Cette méthode doit être implémentée dans TachesDao (ex: @Query("SELECT
        // MAX(t.tacheOrder) FROM Taches t WHERE t.chapitre.id = :chapitreId"))
        Optional<Integer> maxOrder = tachesRepository.findMaxTacheOrderByChapitreId(chapitreId);
        return maxOrder.orElse(0);
    }

    // ------------------------------------------------------------------
    // NOUVELLE MÉTHODE : Ajouter une liste de tâches avec indexation automatique
    // ------------------------------------------------------------------

    @Override
    @Transactional // Assure l'atomicité de l'opération
    public List<TachesResDto> createMultiple(List<AjouterTacheDto> dtos) {
        if (dtos == null || dtos.isEmpty()) {
            return new ArrayList<>();
        }

        // Vérifier le chapitre une seule fois
        String chapitreId = dtos.get(0).getChapitreId();
        if (chapitreId == null) {
            throw new IllegalArgumentException("ChapitreId est manquant pour les tâches.");
        }

        Chapitre chapitre = chapitreRepository.findById(chapitreId)
                .orElseThrow(() -> new EntityNotFoundException("Chapitre non trouvé avec ID : " + chapitreId));

        // 1. Trouver le dernier ordre existant dans ce chapitre
        int currentOrder = getLastTacheOrder(chapitreId);

        List<Taches> tachesToSave = new ArrayList<>();

        // 2. Parcourir les DTOs et leur attribuer un ordre séquentiel
        for (AjouterTacheDto dto : dtos) {

            // L'ordre sera le dernier ordre existant + 1, + 2, + 3, etc.
            currentOrder++;

            Taches tache = Taches.builder()
                    .name(dto.getName())
                    .description(dto.getDescription())
                    .completed(dto.getCompleted() != null ? dto.getCompleted() : false)
                    .chapitre(chapitre)
                    .tacheOrder(currentOrder) // Assigner le nouvel ordre
                    .stepType(dto.getStepType()) // Ajout stepType
                    // TODO: Ajouter markdownContent si nécessaire
                    .build();

            tachesToSave.add(tache);
        }

        // 3. Sauvegarder toutes les entités
        List<Taches> savedTaches = tachesRepository.saveAll(tachesToSave);

        // 4. Mapper et retourner
        return savedTaches.stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    // ------------------------------------------------------------------
    // CRUD Opérations existantes (Légèrement modifiées pour la complétion)
    // ------------------------------------------------------------------

    @Override
    public TachesResDto create(AjouterTacheDto dto) {
        Chapitre chapitre = chapitreRepository.findById(dto.getChapitreId())
                .orElseThrow(() -> new EntityNotFoundException("Chapitre non trouvé"));

        // Trouver le dernier ordre existant pour cette tâche unique
        int nextOrder = getLastTacheOrder(dto.getChapitreId()) + 1;

        Taches tache = Taches.builder()
                .name(dto.getName())
                .description(dto.getDescription())
                .completed(dto.getCompleted() != null ? dto.getCompleted() : false)
                .tacheOrder(dto.getTacheOrder() > 0 ? dto.getTacheOrder() : nextOrder) // Utiliser l'ordre du DTO si
                                                                                       // fourni, sinon le prochain
                                                                                       // ordre séquentiel
                .chapitre(chapitre)
                .stepType(dto.getStepType()) // Ajout stepType
                // TODO: Ajouter tache.setMarkdownContent(dto.getMarkdownContent()); si
                // nécessaire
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
        // Nécessite findByChapitreId(String) dans TachesDao
        return tachesRepository.findByChapitreId(chapitreId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public TachesResDto update(String id, AjouterTacheDto dto) {
        Taches tache = tachesRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Tâche non trouvée"));

        if (dto.getName() != null)
            tache.setName(dto.getName());
        if (dto.getDescription() != null)
            tache.setDescription(dto.getDescription());
        if (dto.getCompleted() != null) {
            tache.setCompleted(dto.getCompleted());
            // Si la tâche est complétée, on met à jour la date de validation
            if (dto.getCompleted()) {
                tache.setDateValidation(LocalDateTime.now());
            } else {
                tache.setDateValidation(null);
            }
        }
        if (dto.getStepType() != null) {
            tache.setStepType(dto.getStepType());
        }
        if (dto.getTacheOrder() > 0)
            tache.setTacheOrder(dto.getTacheOrder());
        // TODO: Ajouter la mise à jour du Chapitre ou d'autres champs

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
                .tacheOrder(tache.getTacheOrder()) // Ajout de tacheOrder
                .stepType(tache.getStepType())
                // TODO: Ajouter markdownContent et dateValidation
                .chapitreId(tache.getChapitre() != null ? tache.getChapitre().getId() : null)
                .build();
    }

    // Note: L'interface TachesService doit inclure les déclarations :
    // int getLastTacheOrder(String chapitreId);
    // List<TachesResDto> createMultiple(List<AjouterTacheDto> dtos);

    @Override
    public List<TachesResDto> getByStepType(bouda.med.company.models.enums.StepType stepType) {
        return tachesRepository.findByStepType(stepType).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public TachesResDto createPrincipal(AjouterTacheDto dto) {
        // Force StepType to PRINCIPAL
        dto.setStepType(bouda.med.company.models.enums.StepType.PRINCIPAL);
        return create(dto);
    }
}
