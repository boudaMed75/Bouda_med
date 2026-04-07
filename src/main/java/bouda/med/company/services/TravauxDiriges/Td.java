package bouda.med.company.services.TravauxDiriges;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import bouda.med.company.DTO.common.ContentDetailsDto;
import bouda.med.company.DTO.common.LinkChaptersDto;
import bouda.med.company.DTO.travauxDiriges.AjouterTravauxDirigesDto;
import bouda.med.company.DTO.travauxDiriges.TravauxDirigesResDto;

@Service
public class Td implements TravauxDirigesService {

    @Override
    public TravauxDirigesResDto create(AjouterTravauxDirigesDto dto) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'create'");
    }

    @Override
    public TravauxDirigesResDto getById(String id) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getById'");
    }

    @Override
    public List<TravauxDirigesResDto> getAll() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getAll'");
    }

    @Override
    public List<TravauxDirigesResDto> getBySousModule(String sousModuleId) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getBySousModule'");
    }

    @Override
    public TravauxDirigesResDto update(String id, AjouterTravauxDirigesDto dto) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'update'");
    }

    @Override
    public void delete(String id) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'delete'");
    }

    @Override
    public TravauxDirigesResDto uploadPdf(String id, MultipartFile file) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'uploadPdf'");
    }

    @Override
    public TravauxDirigesResDto updateContent(String id, ContentDetailsDto dto) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'updateContent'");
    }

    @Override
    public TravauxDirigesResDto linkChapters(String id, LinkChaptersDto dto) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'linkChapters'");
    }

}
