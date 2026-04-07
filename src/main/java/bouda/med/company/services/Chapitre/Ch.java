package bouda.med.company.services.Chapitre;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import bouda.med.company.DTO.chapitre.AjouterChapitreAvecTachesDto;
import bouda.med.company.DTO.chapitre.AjouterChapitreDto;
import bouda.med.company.DTO.chapitre.ChapitreResDto;
import bouda.med.company.models.enums.StepType;

@Service
public class Ch implements ChapitreService {

    @Override
    public ChapitreResDto create(AjouterChapitreDto dto) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'create'");
    }

    @Override
    public boolean createChapitreAvecTaches(List<AjouterChapitreAvecTachesDto> dto) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'createChapitreAvecTaches'");
    }

    @Override
    public Map<String, List<AjouterChapitreDto>> craetePlusieurChapitre(List<AjouterChapitreDto> chapitreDtos) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'craetePlusieurChapitre'");
    }

    @Override
    public ChapitreResDto getById(String id) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getById'");
    }

    @Override
    public List<ChapitreResDto> getAll() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getAll'");
    }

    @Override
    public List<ChapitreResDto> getBySousModule(String sousModuleId) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getBySousModule'");
    }

    @Override
    public ChapitreResDto update(String id, AjouterChapitreDto dto) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'update'");
    }

    @Override
    public void delete(String id) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'delete'");
    }

    @Override
    public List<ChapitreResDto> getByStepType(StepType stepType) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getByStepType'");
    }

    @Override
    public ChapitreResDto createPrincipal(AjouterChapitreDto dto) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'createPrincipal'");
    }

}
