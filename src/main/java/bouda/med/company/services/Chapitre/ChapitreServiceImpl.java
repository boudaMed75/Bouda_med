package bouda.med.company.services.Chapitre;

import bouda.med.company.DTO.chapitre.AjouterChapitreDto;
import bouda.med.company.DTO.chapitre.ChapitreResDto;
import bouda.med.company.DTO.tache.TachesResDto;
import bouda.med.company.dao.ChapitreDao;
import bouda.med.company.dao.SousModuleDao;
import bouda.med.company.exception.EntityNotFoundException;
import bouda.med.company.models.Chapitre;
import bouda.med.company.models.SousModules;
import bouda.med.company.models.Taches;
import bouda.med.company.DTO.chapitre.AjouterChapitreAvecTachesDto;
import bouda.med.company.DTO.chapitre.ChapitreAvecTachesResDto;
import bouda.med.company.DTO.tache.AjouterTacheDto;
import bouda.med.company.dao.TachesDao;
import bouda.med.company.DTO.tache.TacheResDto;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ChapitreServiceImpl implements ChapitreService {

        private final ChapitreDao chapitreRepository;
        private final SousModuleDao sousModulesRepository;
        private final TachesDao tachesRepository;

        @Override
        public ChapitreResDto create(AjouterChapitreDto dto) {
                SousModules sousModule = sousModulesRepository.findById(dto.getSous_mo())
                                .orElseThrow(() -> new EntityNotFoundException("Sous-module non trouvé"));

                Chapitre chapitre = Chapitre.builder()
                                .name(dto.getName())
                                .description(dto.getDescription())
                                .sousModules(sousModule)
                                .chapitreContent(dto.getChapitreContent())
                                .stepType(dto.getStepType())
                                .order(dto.getOrder())
                                .build();

                Chapitre saved = chapitreRepository.save(chapitre);
                return mapToDto(saved);
        }

        @Override
        // Dans votre classe de service (ChapitreService ou similaire)
        public boolean createChapitreAvecTaches(List<AjouterChapitreAvecTachesDto> dtos) {
                if (dtos == null || dtos.isEmpty()) {
                        return true; // Rien à créer
                }

                boolean overallSuccess = true;

                for (AjouterChapitreAvecTachesDto dto : dtos) {
                        try {
                                // 1. Trouver le Sous-module (ou lever une exception si non trouvé)
                                SousModules sousModule = sousModulesRepository.findById(dto.getSous_mo())
                                                .orElseThrow(() -> new EntityNotFoundException("Sous-module avec ID "
                                                                + dto.getSous_mo() + " non trouvé"));

                                // 2. Créer le Chapitre
                                Chapitre chapitre = Chapitre.builder()
                                                .name(dto.getName())
                                                .description(dto.getDescription())
                                                .chapitreContent(dto.getChapitreContent()) // Nouveau champ ajouté
                                                .sousModules(sousModule)
                                                .stepType(dto.getStepType())
                                                .order(dto.getOrder())
                                                .build();

                                Chapitre savedChapitre = chapitreRepository.save(chapitre);

                                // 3. Créer les Tâches si fournies
                                if (dto.getTaches() != null) {
                                        int order = 0;
                                        for (AjouterTacheDto tacheDto : dto.getTaches()) {
                                                // Utiliser tacheOrder du DTO si fourni, sinon utiliser le compteur
                                                // local
                                                int finalOrder = (tacheDto.getTacheOrder() > 0)
                                                                ? tacheDto.getTacheOrder()
                                                                : ++order;

                                                Taches tache = Taches.builder()
                                                                .name(tacheDto.getName())
                                                                .description(tacheDto.getDescription())
                                                                .completed(tacheDto.getCompleted() != null
                                                                                ? tacheDto.getCompleted()
                                                                                : false)
                                                                .chapitre(savedChapitre)
                                                                .tacheOrder(finalOrder)
                                                                .stepType(tacheDto.getStepType())
                                                                .build();

                                                tachesRepository.save(tache);
                                        }
                                }

                                // 4. (Optionnel) Mise à jour ou rafraîchissement non nécessaire pour le retour
                                // 'boolean',
                                // mais on peut le laisser si d'autres parties du code en dépendent.
                                // Chapitre refreshedChapitre =
                                // chapitreRepository.findById(savedChapitre.getId()).orElse(savedChapitre);

                        } catch (EntityNotFoundException e) {
                                // Loguer l'erreur ou gérer la non-trouvaille du sous-module
                                System.err.println("Erreur de création de chapitre: " + e.getMessage());
                                overallSuccess = false; // Marquer l'échec sans arrêter la boucle si non transactionnel
                        } catch (Exception e) {
                                System.err.println("Erreur inattendue lors de la création d'un chapitre: "
                                                + e.getMessage());
                                overallSuccess = false;
                        }
                }

                // Retourner le statut global
                return overallSuccess;
        }

        @Override
        public ChapitreResDto getById(String id) {
                Chapitre chapitre = chapitreRepository.findById(id)
                                .orElseThrow(() -> new EntityNotFoundException("Chapitre non trouvé"));
                return mapToDto(chapitre);
        }

        @Override
        public List<ChapitreResDto> getAll() {
                return chapitreRepository.findAll().stream()
                                .map(this::mapToDto)
                                .collect(Collectors.toList());
        }

        @Override
        public List<ChapitreResDto> getBySousModule(String sousModuleId) {
                return chapitreRepository.findBySousModulesId(sousModuleId).stream()
                                .map(this::mapToDto)
                                .collect(Collectors.toList());
        }

        @Override
        public ChapitreResDto update(String id, AjouterChapitreDto dto) {
                Chapitre chapitre = chapitreRepository.findById(id)
                                .orElseThrow(() -> new EntityNotFoundException("Chapitre non trouvé"));

                if (dto.getName() != null)
                        chapitre.setName(dto.getName());
                if (dto.getDescription() != null)
                        chapitre.setDescription(dto.getDescription());
                if (dto.getSous_mo() != null) {
                        SousModules sousModule = sousModulesRepository.findById(dto.getSous_mo())
                                        .orElseThrow(() -> new EntityNotFoundException("Sous-module non trouvé"));
                        chapitre.setSousModules(sousModule);
                }

                if (dto.getStepType() != null) {
                        chapitre.setStepType(dto.getStepType());
                }

                Chapitre updated = chapitreRepository.save(chapitre);
                return mapToDto(updated);
        }

        @Override
        public void delete(String id) {
                if (!chapitreRepository.existsById(id)) {
                        throw new EntityNotFoundException("Chapitre non trouvé");
                }
                chapitreRepository.deleteById(id);
        }

        private ChapitreResDto mapToDto(Chapitre chapitre) {
                List<TachesResDto> tachesDtos = chapitre.getTaches() != null ? chapitre.getTaches().stream()
                                .map(tache -> TachesResDto.builder()
                                                .id(tache.getId())
                                                .name(tache.getName())
                                                .description(tache.getDescription())
                                                .completed(tache.getCompleted())
                                                .chapitreId(tache.getChapitre() != null ? tache.getChapitre().getId()
                                                                : null)
                                                .tacheOrder(tache.getTacheOrder())
                                                .dateValidation(tache.getDateValidation())
                                                .stepType(tache.getStepType())
                                                .build())
                                .collect(Collectors.toList()) : null;

                return ChapitreResDto.builder()
                                .id(chapitre.getId())
                                .name(chapitre.getName())
                                .description(chapitre.getDescription())
                                .chapitreContent(chapitre.getChapitreContent())
                                .taches(tachesDtos)
                                .sousModuleId(chapitre.getSousModules() != null ? chapitre.getSousModules().getId()
                                                : null)
                                .stepType(chapitre.getStepType())
                                .build();
        }

        private ChapitreAvecTachesResDto mapToDtoWithTaches(Chapitre chapitre) {
                List<TacheResDto> tachesDtos = chapitre.getTaches() != null ? chapitre.getTaches().stream()
                                .map(tache -> TacheResDto.builder()
                                                .id(tache.getId())
                                                .name(tache.getName())
                                                .description(tache.getDescription())
                                                .completed(tache.getCompleted())
                                                .chapitreId(tache.getChapitre() != null ? tache.getChapitre().getId()
                                                                : null)
                                                .tacheOrder(tache.getTacheOrder())
                                                .dateValidation(tache.getDateValidation())
                                                .stepType(tache.getStepType())
                                                .build())
                                .collect(Collectors.toList()) : null;

                return ChapitreAvecTachesResDto.builder()
                                .id(chapitre.getId())
                                .name(chapitre.getName())
                                .description(chapitre.getDescription())
                                .chapitreContent(chapitre.getChapitreContent())
                                .taches(tachesDtos)
                                .sousModuleId(chapitre.getSousModules() != null ? chapitre.getSousModules().getId()
                                                : null)
                                .build();
        }

        @Override
        public Map<String, List<AjouterChapitreDto>> craetePlusieurChapitre(List<AjouterChapitreDto> chapitreDtos) {

                // Initialisation de la structure de retour
                Map<String, List<AjouterChapitreDto>> resultMap = new HashMap<>();
                resultMap.put("success", new ArrayList<>());
                resultMap.put("failure", new ArrayList<>());

                if (chapitreDtos == null || chapitreDtos.isEmpty()) {
                        return resultMap;
                }

                for (AjouterChapitreDto dto : chapitreDtos) {
                        try {
                                // 1. Vérification de l'ID du Sous-module
                                if (dto.getSous_mo() == null) {
                                        throw new IllegalArgumentException(
                                                        "SousModuleId est manquant pour un chapitre.");
                                }

                                // 2. Trouver le Sous-module
                                SousModules sousModule = sousModulesRepository.findById(dto.getSous_mo())
                                                .orElseThrow(() -> new EntityNotFoundException(
                                                                "Sous-module non trouvé avec ID : "
                                                                                + dto.getSous_mo()));

                                Chapitre chapitre = Chapitre.builder()
                                                .name(dto.getName())
                                                .description(dto.getDescription())
                                                .chapitreContent(dto.getChapitreContent()) // Assumer l'existence de ce
                                                                                           // champ
                                                .sousModules(sousModule)
                                                .stepType(dto.getStepType())
                                                .order(dto.getOrder())
                                                .build();

                                // 4. Sauvegarder
                                chapitreRepository.save(chapitre);

                                // 5. Ajouter à la liste de succès
                                resultMap.get("success").add(dto);

                        } catch (EntityNotFoundException e) {
                                // Gérer les erreurs de non-trouvaille (Sous-module)
                                System.err.println("Échec de création de chapitre pour " + dto.getName() + " : "
                                                + e.getMessage());
                                resultMap.get("failure").add(dto);

                        } catch (Exception e) {
                                // Gérer les autres exceptions (contraintes de base de données, champs
                                // manquants, etc.)
                                System.err.println("Erreur inattendue lors de la création du chapitre " + dto.getName()
                                                + " : " + e.getMessage());
                                resultMap.get("failure").add(dto);
                        }
                }

                return resultMap;
        }

        @Override
        public List<ChapitreResDto> getByStepType(bouda.med.company.models.enums.StepType stepType) {
                return chapitreRepository.findByStepType(stepType).stream()
                                .map(this::mapToDto)
                                .collect(Collectors.toList());
        }

        @Override
        public ChapitreResDto createPrincipal(AjouterChapitreDto dto) {
                // Force StepType to PRINCIPAL
                dto.setStepType(bouda.med.company.models.enums.StepType.PRINCIPAL);
                return create(dto);
        }
}
