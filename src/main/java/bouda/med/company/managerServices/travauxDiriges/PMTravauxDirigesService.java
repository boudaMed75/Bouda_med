package bouda.med.company.managerServices.travauxDiriges;

import bouda.med.company.DTO.travauxDiriges.AjouterTravauxDirigesDto;
import bouda.med.company.DTO.travauxDiriges.TravauxDirigesResDto;
import bouda.med.company.DTO.common.ContentDetailsDto;
import bouda.med.company.DTO.common.LinkChaptersDto;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface PMTravauxDirigesService {

    TravauxDirigesResDto create(AjouterTravauxDirigesDto dto);

    TravauxDirigesResDto getById(String id);

    List<TravauxDirigesResDto> getBySousModule(String sousModuleId);

    TravauxDirigesResDto update(String id, AjouterTravauxDirigesDto dto);

    void delete(String id);

    TravauxDirigesResDto uploadPdf(String id, MultipartFile file);

    TravauxDirigesResDto updateContent(String id, ContentDetailsDto dto);

    TravauxDirigesResDto linkChapters(String id, LinkChaptersDto dto);
}
