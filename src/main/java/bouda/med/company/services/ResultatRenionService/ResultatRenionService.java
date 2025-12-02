package bouda.med.company.services.ResultatRenionService;

import bouda.med.company.DTO.ResultatRenion.AjouterResultatRenionReqDto;
import bouda.med.company.DTO.ResultatRenion.ModifierResultatRenionReqDto;
import bouda.med.company.DTO.ResultatRenion.ResultatRenionResDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.sql.Date;
import java.util.List;

public interface ResultatRenionService {
    ResultatRenionResDto createResultatRenion(AjouterResultatRenionReqDto resultatDto);
    ResultatRenionResDto updateResultatRenion(String id, ModifierResultatRenionReqDto resultatDto);
    void deleteResultatRenion(String id);
    ResultatRenionResDto getResultatRenionById(String id);
    List<ResultatRenionResDto> getAllResultatRenions();
    Page<ResultatRenionResDto> getAllResultatRenions(Pageable pageable);
    List<ResultatRenionResDto> getResultatRenionsByDemande(String demandeId);
    List<ResultatRenionResDto> getResultatRenionsByDateRange(Date startDate, Date endDate);
    List<ResultatRenionResDto> searchResultatRenionsByTitle(String title);
}
