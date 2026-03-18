package bouda.med.company.managerServices.travauxPratiques;

import bouda.med.company.DTO.common.ContentDetailsDto;
import bouda.med.company.DTO.common.LinkChaptersDto;
import bouda.med.company.DTO.travauxPratiques.AjouterTravauxPratiquesDto;
import bouda.med.company.DTO.travauxPratiques.TravauxPratiquesResDto;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface PMTravauxPratiquesService {

    TravauxPratiquesResDto create(AjouterTravauxPratiquesDto dto);

    TravauxPratiquesResDto getById(String id);

    List<TravauxPratiquesResDto> getBySousModule(String sousModuleId);

    TravauxPratiquesResDto update(String id, AjouterTravauxPratiquesDto dto);

    void delete(String id);

    TravauxPratiquesResDto uploadPdf(String id, MultipartFile file);

    TravauxPratiquesResDto updateContent(String id, ContentDetailsDto dto);

    TravauxPratiquesResDto linkChapters(String id, LinkChaptersDto dto);
}
