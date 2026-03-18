package bouda.med.company.services.DemandeEnService;

import bouda.med.company.DTO.DemandeEn.AjouterDemandeReqDto;
import bouda.med.company.DTO.DemandeEn.DemandeResDto;
import bouda.med.company.DTO.DemandeEn.TraiterDemandeReqDto;
import bouda.med.company.dao.DemandeEnDao;
import bouda.med.company.dao.ModuleDao;
import bouda.med.company.models.*;
import lombok.RequiredArgsConstructor;
import bouda.med.company.dao.RenionDao;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class DemandeEnServiceImpl implements DemandeEnService {

    private final DemandeEnDao Dao;
    private final ModuleDao modulesDao;
    private final RenionDao renionDao;

    

    @Override
    public DemandeResDto createDemande(AjouterDemandeReqDto demandeDto) {
        Modules module = modulesDao.findById(demandeDto.getModuleId())
                .orElseThrow(() -> new RuntimeException("Module not found"));
        
        DemandeEn demande = DemandeEn.builder()
                .titre(demandeDto.getTitre())
                .description(demandeDto.getDescription())
                .dateDemande(LocalDate.now())
                .acceptation(false)
                .demandedModel(module)
                .build();
        
        DemandeEn savedDemande = Dao.save(demande);
        return mapToDto(savedDemande);
    }

    @Override
    public DemandeResDto traiterDemande(String id, TraiterDemandeReqDto traitementDto) {
        DemandeEn demande = Dao.findById(id)
                .orElseThrow(() -> new RuntimeException("Demande not found"));
        
        Renion renion = renionDao.findById(traitementDto.getRenionId())
                .orElseThrow(() -> new RuntimeException("Renion not found"));
        
        demande.setAcceptation(traitementDto.isAcceptation());
        demande.setDateAcceptation(LocalDate.now());
        demande.setDemandeRenion(renion);
        
        DemandeEn updatedDemande = Dao.save(demande);
        return mapToDto(updatedDemande);
    }

    @Override
    public List<DemandeResDto> getAllDemandes() {
        return Dao.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<DemandeResDto> getDemandesEnAttente() {
        return Dao.findByAcceptationIsFalse().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<DemandeResDto> getDemandesByRenion(String renionId) {
        return Dao.findByDemandeRenionId(renionId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public DemandeResDto getDemandeById(String id) {
        return Dao.findById(id)
                .map(this::mapToDto)
                .orElseThrow(() -> new RuntimeException("Demande not found"));
    }

    private DemandeResDto mapToDto(DemandeEn demande) {
        return DemandeResDto.builder()
                .id(demande.getId())
                .titre(demande.getTitre())
                .description(demande.getDescription())
                .dateDemande(demande.getDateDemande())
                .acceptation(demande.getAcceptation())
                .dateAcceptation(demande.getDateAcceptation())
                .renionId(demande.getDemandeRenion() != null ? demande.getDemandeRenion().getId() : null)
                .moduleId(demande.getDemandedModel() != null ? demande.getDemandedModel().getId() : null)
                .resultatIds(demande.getResultatRenions() != null ?
                    demande.getResultatRenions().stream()
                        .map(ResultatRenion::getId)
                        .collect(Collectors.toList()) : null)
                .build();
    }
}
