package bouda.med.company.managerServices.resolution;

import bouda.med.company.DTO.ResolutionRenion.AjouterResolutionReqDto;
import bouda.med.company.DTO.ResolutionRenion.ResolutionResDto;
import bouda.med.company.DTO.ObjectifRenion.AjouterObjectifAvecResolutionsDto;
import bouda.med.company.DTO.ObjectifRenion.ObjectifResDto;
import bouda.med.company.dao.ObjectifRenionDao;
import bouda.med.company.dao.RenionDao;
import bouda.med.company.dao.ResolutionDao;
import bouda.med.company.exception.EntityNotFoundException;
import bouda.med.company.models.Objectif;
import bouda.med.company.models.Renion;
import bouda.med.company.models.Resolution;
import bouda.med.company.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PMResolutionServiceImpl implements PMResolutionService {

    private final ResolutionDao resolutionDao;
    private final ObjectifRenionDao objectifDao;
    private final RenionDao renionDao;
    private final SecurityUtils securityUtils;

    @Override
    @Transactional
    public ObjectifResDto createObjectifWithResolutions(AjouterObjectifAvecResolutionsDto dto) {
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
        
        Objectif savedObjectif = objectifDao.save(objectif);

        List<Resolution> resolutions = new ArrayList<>();
        if (dto.getResolutions() != null && !dto.getResolutions().isEmpty()) {
            for (AjouterResolutionReqDto resDto : dto.getResolutions()) {
                Resolution resolution = Resolution.builder()
                        .title(resDto.getTitle())
                        .description(resDto.getDescription())
                        .objectif(savedObjectif)
                        .build();
                resolutions.add(resolutionDao.save(resolution));
            }
        }
        savedObjectif.setResolutions(resolutions);

        return mapToObjectifDto(savedObjectif);
    }

    @Override
    @Transactional
    public ResolutionResDto createResolution(AjouterResolutionReqDto dto) {
        String chefId = securityUtils.getCurrentUserIdOrThrow();

        Objectif objectif = objectifDao.findById(dto.getObjectifId())
                .orElseThrow(() -> new EntityNotFoundException("Objectif not found"));

        if (!objectif.getObjRenion().getProjetRenion().getChef().getId().equals(chefId)) {
            throw new SecurityException("Only the project chef can add a resolution to this objectif");
        }

        Resolution resolution = Resolution.builder()
                .title(dto.getTitle())
                .description(dto.getDescription())
                .objectif(objectif)
                .build();

        return mapToDto(resolutionDao.save(resolution));
    }

    @Override
    public ResolutionResDto getResolutionById(String id) {
        String chefId = securityUtils.getCurrentUserIdOrThrow();

        Resolution resolution = resolutionDao.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Resolution not found"));

        if (!resolution.getObjectif().getObjRenion().getProjetRenion().getChef().getId().equals(chefId)) {
            throw new SecurityException("Only the project chef can view this resolution");
        }

        return mapToDto(resolution);
    }

    @Override
    public List<ResolutionResDto> getResolutionsByObjectif(String objectifId) {
        String chefId = securityUtils.getCurrentUserIdOrThrow();

        Objectif objectif = objectifDao.findById(objectifId)
                .orElseThrow(() -> new EntityNotFoundException("Objectif not found"));

        if (!objectif.getObjRenion().getProjetRenion().getChef().getId().equals(chefId)) {
            throw new SecurityException("Only the project chef can view resolutions of this objectif");
        }

        return resolutionDao.findByObjectifId(objectifId)
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ResolutionResDto updateResolution(String id, AjouterResolutionReqDto dto) {
        String chefId = securityUtils.getCurrentUserIdOrThrow();

        Resolution resolution = resolutionDao.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Resolution not found"));

        if (!resolution.getObjectif().getObjRenion().getProjetRenion().getChef().getId().equals(chefId)) {
            throw new SecurityException("Only the project chef can update this resolution");
        }

        // Si l'ID de l'objectif est fourni et a changé
        if (dto.getObjectifId() != null && !dto.getObjectifId().equals(resolution.getObjectif().getId())) {
             Objectif newObjectif = objectifDao.findById(dto.getObjectifId())
                     .orElseThrow(() -> new EntityNotFoundException("New Objectif not found"));
             if (!newObjectif.getObjRenion().getProjetRenion().getChef().getId().equals(chefId)) {
                 throw new SecurityException("Cannot move resolution to an objectif of another project");
             }
             resolution.setObjectif(newObjectif);
        }

        if (dto.getTitle() != null) resolution.setTitle(dto.getTitle());
        if (dto.getDescription() != null) resolution.setDescription(dto.getDescription());

        return mapToDto(resolutionDao.save(resolution));
    }

    @Override
    @Transactional
    public void deleteResolution(String id) {
        String chefId = securityUtils.getCurrentUserIdOrThrow();

        Resolution resolution = resolutionDao.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Resolution not found"));

        if (!resolution.getObjectif().getObjRenion().getProjetRenion().getChef().getId().equals(chefId)) {
            throw new SecurityException("Only the project chef can delete this resolution");
        }

        resolutionDao.delete(resolution);
    }

    private ResolutionResDto mapToDto(Resolution resolution) {
        return ResolutionResDto.builder()
                .id(resolution.getId())
                .title(resolution.getTitle())
                .description(resolution.getDescription())
                .objectifId(resolution.getObjectif() != null ? resolution.getObjectif().getId() : null)
                .build();
    }

    private ObjectifResDto mapToObjectifDto(Objectif objectif) {
        List<String> resolutionsList = (objectif.getResolutions() != null) 
            ? objectif.getResolutions().stream().map(Resolution::getId).collect(Collectors.toList()) 
            : null;

        return ObjectifResDto.builder()
                .id(objectif.getId())
                .titre(objectif.getTitre())
                .description(objectif.getDescription())
                .renionId(objectif.getObjRenion() != null ? objectif.getObjRenion().getId() : null)
                .resolutionIds(resolutionsList)
                .build();
    }
}
