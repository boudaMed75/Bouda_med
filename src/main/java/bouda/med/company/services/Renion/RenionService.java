package bouda.med.company.services.Renion;

import bouda.med.company.DTO.Renion.AjouterRenionReqDto;
import bouda.med.company.DTO.Renion.RenionResDto;
import java.util.List;

public interface RenionService {
    RenionResDto createRenion(AjouterRenionReqDto renionDto);
    List<RenionResDto> getAllRenions();
    RenionResDto getRenionById(String id);
    RenionResDto updateRenion(String id, AjouterRenionReqDto renionDto);
    void deleteRenion(String id);
    List<RenionResDto> getRenionsByProjet(String projetId);
}