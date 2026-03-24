package bouda.med.company.services.mecanismSuivreService;

import bouda.med.company.DTO.MecanismSuivre.AjouterMecanismSuivreReqDto;
import bouda.med.company.DTO.MecanismSuivre.MecanismSuivreResDto;
import java.util.List;

public interface MecanismSuivreService {
    MecanismSuivreResDto createMecanismSuivre(AjouterMecanismSuivreReqDto mecanismSuivreDto);
    List<MecanismSuivreResDto> getAllMecanismSuivres();
    MecanismSuivreResDto getMecanismSuivreById(String id);
    MecanismSuivreResDto updateMecanismSuivre(String id, AjouterMecanismSuivreReqDto mecanismSuivreDto);
    void deleteMecanismSuivre(String id);
    List<MecanismSuivreResDto> getMecanismSuivresByResultatRenion(String resultatRenionId);
}
