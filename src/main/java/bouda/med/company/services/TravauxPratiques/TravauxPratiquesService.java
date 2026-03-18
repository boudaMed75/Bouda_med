package bouda.med.company.services.TravauxPratiques;

import bouda.med.company.DTO.travauxPratiques.AjouterTravauxPratiquesDto;
import bouda.med.company.DTO.travauxPratiques.TravauxPratiquesResDto;

import java.util.List;

public interface TravauxPratiquesService {
    TravauxPratiquesResDto create(AjouterTravauxPratiquesDto dto);

    TravauxPratiquesResDto getById(String id);

    List<TravauxPratiquesResDto> getAll();

    List<TravauxPratiquesResDto> getBySousModule(String sousModuleId);

    TravauxPratiquesResDto update(String id, AjouterTravauxPratiquesDto dto);

    void delete(String id);

    TravauxPratiquesResDto uploadPdf(String id, org.springframework.web.multipart.MultipartFile file);

    TravauxPratiquesResDto updateContent(String id, bouda.med.company.DTO.common.ContentDetailsDto dto);

    TravauxPratiquesResDto linkChapters(String id, bouda.med.company.DTO.common.LinkChaptersDto dto);
}
