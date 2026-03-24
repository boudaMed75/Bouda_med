package bouda.med.company.services.mecanismSuivreService;

import bouda.med.company.DTO.MecanismSuivre.AjouterMecanismSuivreReqDto;
import bouda.med.company.DTO.MecanismSuivre.MecanismSuivreResDto;
import bouda.med.company.controller.Admin.ResultatRenionController;
import bouda.med.company.dao.ResultatRenionDao;
import bouda.med.company.models.MecanismSuivre;
import bouda.med.company.models.ResultatRenion;
import bouda.med.company.repositories.MecanismSuivreRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MecanismSuivreServiceImpl implements MecanismSuivreService {

    private final MecanismSuivreRepository mecanismSuivreRepository;
    private final ResultatRenionDao resultatRenionRepository;

    private MecanismSuivreResDto mapToDto(MecanismSuivre mecanismSuivre) {
        return MecanismSuivreResDto.builder()
                .id(mecanismSuivre.getId())
                .title(mecanismSuivre.getTitle())
                .description(mecanismSuivre.getDescription())
                .date_finish(mecanismSuivre.getDateFinish())
                .is_finished(mecanismSuivre.getIsFinished())
                .is_faied(mecanismSuivre.getIsFailed())
                .result_id(mecanismSuivre.getResult() != null ? mecanismSuivre.getResult().getId() : null)
                .build();
    }

    private MecanismSuivre mapToEntity(AjouterMecanismSuivreReqDto dto) {
        ResultatRenion result = resultatRenionRepository.findById(dto.getResult_id())
                .orElseThrow(() -> new RuntimeException("ResultatRenion not found"));
        
        return MecanismSuivre.builder()
                .title(dto.getTitle())
                .description(dto.getDescription())
                .dateFinish(dto.getDate_finish())
                .isFinished(dto.getIs_finished())
                .isFailed(dto.getIs_faied())
                .result(result)
                .build();
    }

    @Override
    public MecanismSuivreResDto createMecanismSuivre(AjouterMecanismSuivreReqDto mecanismSuivreDto) {
        MecanismSuivre mecanismSuivre = mapToEntity(mecanismSuivreDto);
        MecanismSuivre savedMecanismSuivre = mecanismSuivreRepository.save(mecanismSuivre);
        return mapToDto(savedMecanismSuivre);
    }

    @Override
    public List<MecanismSuivreResDto> getAllMecanismSuivres() {
        return mecanismSuivreRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public MecanismSuivreResDto getMecanismSuivreById(String id) {
        MecanismSuivre mecanismSuivre = mecanismSuivreRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("MecanismSuivre not found"));
        return mapToDto(mecanismSuivre);
    }

    @Override
    public MecanismSuivreResDto updateMecanismSuivre(String id, AjouterMecanismSuivreReqDto mecanismSuivreDto) {
        MecanismSuivre existingMecanismSuivre = mecanismSuivreRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("MecanismSuivre not found"));
        
        MecanismSuivre updatedMecanismSuivre = mapToEntity(mecanismSuivreDto);
        updatedMecanismSuivre.setId(id);
        
        MecanismSuivre savedMecanismSuivre = mecanismSuivreRepository.save(updatedMecanismSuivre);
        return mapToDto(savedMecanismSuivre);
    }

    @Override
    public void deleteMecanismSuivre(String id) {
        mecanismSuivreRepository.deleteById(id);
    }

    @Override
    public List<MecanismSuivreResDto> getMecanismSuivresByResultatRenion(String resultatRenionId) {
        ResultatRenion resultatRenion = resultatRenionRepository.findById(resultatRenionId)
                .orElseThrow(() -> new RuntimeException("ResultatRenion not found"));
        
        return mecanismSuivreRepository.findByResult(resultatRenion).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }
}
