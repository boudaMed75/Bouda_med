package bouda.med.company.managerServices.objectif;

import bouda.med.company.DTO.ObjectifRenion.AjouterObjectifReqDto;
import bouda.med.company.DTO.ObjectifRenion.ObjectifResDto;
import bouda.med.company.dao.ObjectifRenionDao;
import bouda.med.company.dao.RenionDao;
import bouda.med.company.exception.EntityNotFoundException;
import bouda.med.company.models.Objectif;
import bouda.med.company.models.Renion;
import bouda.med.company.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PMObjectifServiceImpl implements PMObjectifService {

    private final ObjectifRenionDao objectifDao;
    private final RenionDao renionDao;
    private final SecurityUtils securityUtils;

    @Override
    @Transactional
    public ObjectifResDto createObjectif(AjouterObjectifReqDto dto) {
        String chefId = securityUtils.getCurrentUserIdOrThrow();

        Renion renion = renionDao.findById(dto.getRenionId())
                .orElseThrow(() -> new EntityNotFoundException("Renion not found"));

        if (!renion.getProjetRenion().getChef().getId().equals(chefId)) {
            throw new SecurityException("Only the project chef can add an objectif to this renion");
        }

        Objectif objectif = Objectif.builder()
                .titre(dto.getTitre())
                .description(dto.getDescription())
                .objRenion(renion)
                .build();

        return mapToDto(objectifDao.save(objectif));
    }

    @Override
    public ObjectifResDto getObjectifById(String id) {
        String chefId = securityUtils.getCurrentUserIdOrThrow();

        Objectif objectif = objectifDao.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Objectif not found"));

        if (!objectif.getObjRenion().getProjetRenion().getChef().getId().equals(chefId)) {
            throw new SecurityException("Only the project chef can view this objectif");
        }

        return mapToDto(objectif);
    }

    @Override
    public List<ObjectifResDto> getObjectifsByRenion(String renionId) {
        String chefId = securityUtils.getCurrentUserIdOrThrow();

        Renion renion = renionDao.findById(renionId)
                .orElseThrow(() -> new EntityNotFoundException("Renion not found"));

        if (!renion.getProjetRenion().getChef().getId().equals(chefId)) {
            throw new SecurityException("Only the project chef can view objectifs of this renion");
        }

        return objectifDao.findByObjRenionId(renionId)
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ObjectifResDto updateObjectif(String id, AjouterObjectifReqDto dto) {
        String chefId = securityUtils.getCurrentUserIdOrThrow();

        Objectif objectif = objectifDao.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Objectif not found"));

        if (!objectif.getObjRenion().getProjetRenion().getChef().getId().equals(chefId)) {
            throw new SecurityException("Only the project chef can update this objectif");
        }

        // Si l'ID de la réunion est fourni et a changé
        if (dto.getRenionId() != null && !dto.getRenionId().equals(objectif.getObjRenion().getId())) {
             Renion newRenion = renionDao.findById(dto.getRenionId())
                     .orElseThrow(() -> new EntityNotFoundException("New Renion not found"));
             if (!newRenion.getProjetRenion().getChef().getId().equals(chefId)) {
                 throw new SecurityException("Cannot move objectif to a renion of another project");
             }
             objectif.setObjRenion(newRenion);
        }

        if (dto.getTitre() != null) objectif.setTitre(dto.getTitre());
        if (dto.getDescription() != null) objectif.setDescription(dto.getDescription());

        return mapToDto(objectifDao.save(objectif));
    }

    @Override
    @Transactional
    public void deleteObjectif(String id) {
        String chefId = securityUtils.getCurrentUserIdOrThrow();

        Objectif objectif = objectifDao.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Objectif not found"));

        if (!objectif.getObjRenion().getProjetRenion().getChef().getId().equals(chefId)) {
            throw new SecurityException("Only the project chef can delete this objectif");
        }

        objectifDao.delete(objectif);
    }

    private ObjectifResDto mapToDto(Objectif objectif) {
        List<String> resolutions = (objectif.getResolutions() != null) 
            ? objectif.getResolutions().stream().map(r -> r.getId()).collect(Collectors.toList()) 
            : null;

        return ObjectifResDto.builder()
                .id(objectif.getId())
                .titre(objectif.getTitre())
                .description(objectif.getDescription())
                .renionId(objectif.getObjRenion() != null ? objectif.getObjRenion().getId() : null)
                .resolutionIds(resolutions)
                .build();
    }
}
