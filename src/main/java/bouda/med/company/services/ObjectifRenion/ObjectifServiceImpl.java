package bouda.med.company.services.ObjectifRenion;

import bouda.med.company.DTO.ObjectifRenion.AjouterObjectifReqDto;
import bouda.med.company.DTO.ObjectifRenion.BatchObjectifResDto; // Import du nouveau DTO
import bouda.med.company.DTO.ObjectifRenion.ObjectifEchecDto;   // Import du nouveau DTO
import bouda.med.company.DTO.ObjectifRenion.ObjectifResDto;
import bouda.med.company.dao.ObjectifRenionDao;
import bouda.med.company.dao.RenionDao;
import bouda.med.company.models.Objectif;
import bouda.med.company.models.Renion;
import bouda.med.company.models.Resolution;
import lombok.AllArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList; // Import ArrayList
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
@AllArgsConstructor
public class ObjectifServiceImpl implements ObjectifService {

    private final ObjectifRenionDao objectifRepository;
    private final RenionDao renionRepository;

    @Override
    public ObjectifResDto createObjectif(AjouterObjectifReqDto objectifDto) {
        Renion renion = renionRepository.findById(objectifDto.getRenionId())
                .orElseThrow(() -> new RuntimeException("Renion not found"));
        
        Objectif objectif = Objectif.builder()
                .titre(objectifDto.getTitre())
                .description(objectifDto.getDescription())
                .objRenion(renion)
                .build();
        
        Objectif savedObjectif = objectifRepository.save(objectif);
        return mapToDto(savedObjectif);
    }

    // --- NOUVELLE MÉTHODE D'AJOUT DE LISTE ---
    @Override
    public BatchObjectifResDto createObjectifs(List<AjouterObjectifReqDto> objectifsDto) {
        List<ObjectifResDto> succes = new ArrayList<>();
        List<ObjectifEchecDto> echecs = new ArrayList<>();

        for (AjouterObjectifReqDto dto : objectifsDto) {
            try {
                // 1. Vérification de l'existence de la réunion
                Renion renion = renionRepository.findById(dto.getRenionId())
                        .orElseThrow(() -> new RuntimeException("Renion introuvable avec l'ID : " + dto.getRenionId()));

                // 2. Création de l'entité
                Objectif objectif = Objectif.builder()
                        .titre(dto.getTitre())
                        .description(dto.getDescription())
                        .objRenion(renion)
                        .build();

                // 3. Sauvegarde
                Objectif savedObjectif = objectifRepository.save(objectif);
                
                // 4. Ajout à la liste des succès
                succes.add(mapToDto(savedObjectif));

            } catch (Exception e) {
                // 5. En cas d'erreur (Renion pas trouvée, erreur base de données, etc.)
                // On ajoute à la liste des échecs sans arrêter la boucle
                echecs.add(ObjectifEchecDto.builder()
                        .donnees(dto)
                        .erreur(e.getMessage())
                        .build());
            }
        }

        return BatchObjectifResDto.builder()
                .succes(succes)
                .echecs(echecs)
                .build();
    }
    // ------------------------------------------

    @Override
    public List<ObjectifResDto> getAllObjectifs() {
        return objectifRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public ObjectifResDto getObjectifById(String id) {
        return objectifRepository.findById(id)
                .map(this::mapToDto)
                .orElseThrow(() -> new RuntimeException("Objectif not found"));
    }

    @Override
    public List<ObjectifResDto> getObjectifsByRenion(String renionId) {
        return objectifRepository.findByObjRenionId(renionId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public ObjectifResDto updateObjectif(String id, AjouterObjectifReqDto objectifDto) {
        Objectif objectif = objectifRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Objectif not found"));
        
        Renion renion = renionRepository.findById(objectifDto.getRenionId())
                .orElseThrow(() -> new RuntimeException("Renion not found"));
        
        objectif.setTitre(objectifDto.getTitre());
        objectif.setDescription(objectifDto.getDescription());
        objectif.setObjRenion(renion);
        
        Objectif updatedObjectif = objectifRepository.save(objectif);
        return mapToDto(updatedObjectif);
    }

    @Override
    public void deleteObjectif(String id) {
        Objectif objectif = objectifRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Objectif not found"));
        objectifRepository.delete(objectif);
    }

    private ObjectifResDto mapToDto(Objectif objectif) {
        return ObjectifResDto.builder()
                .id(objectif.getId())
                .titre(objectif.getTitre())
                .description(objectif.getDescription())
                .renionId(objectif.getObjRenion() != null ? objectif.getObjRenion().getId() : null)
                .resolutionIds(objectif.getResolutions() != null ? 
                    objectif.getResolutions().stream()
                        .map(Resolution::getId)
                        .collect(Collectors.toList()) : null)
                .build();
    }
}