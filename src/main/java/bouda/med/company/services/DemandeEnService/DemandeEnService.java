package bouda.med.company.services.DemandeEnService;

import bouda.med.company.DTO.DemandeEn.AjouterDemandeReqDto;
import bouda.med.company.DTO.DemandeEn.DemandeResDto;
import bouda.med.company.DTO.DemandeEn.TraiterDemandeReqDto;
import java.util.List;

public interface DemandeEnService {
    DemandeResDto createDemande(AjouterDemandeReqDto demandeDto);
    DemandeResDto traiterDemande(String id, TraiterDemandeReqDto traitementDto);
    List<DemandeResDto> getAllDemandes();
    List<DemandeResDto> getDemandesEnAttente();
    List<DemandeResDto> getDemandesByRenion(String renionId);
    DemandeResDto getDemandeById(String id);
}
