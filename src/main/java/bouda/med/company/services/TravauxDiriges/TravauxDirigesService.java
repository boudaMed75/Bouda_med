package bouda.med.company.services.TravauxDiriges;

import bouda.med.company.DTO.travauxDiriges.AjouterTravauxDirigesDto;
import bouda.med.company.DTO.travauxDiriges.TravauxDirigesResDto;

import java.util.List;

public interface TravauxDirigesService {
    TravauxDirigesResDto create(AjouterTravauxDirigesDto dto);

    TravauxDirigesResDto getById(String id);

    List<TravauxDirigesResDto> getAll();

    List<TravauxDirigesResDto> getBySousModule(String sousModuleId);

    TravauxDirigesResDto update(String id, AjouterTravauxDirigesDto dto);

    void delete(String id);

    TravauxDirigesResDto uploadPdf(String id, org.springframework.web.multipart.MultipartFile file);

    TravauxDirigesResDto updateContent(String id, bouda.med.company.DTO.common.ContentDetailsDto dto);

    TravauxDirigesResDto linkChapters(String id, bouda.med.company.DTO.common.LinkChaptersDto dto);
}
