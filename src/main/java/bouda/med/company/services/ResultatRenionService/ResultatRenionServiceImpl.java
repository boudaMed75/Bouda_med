package bouda.med.company.services.ResultatRenionService;

import bouda.med.company.DTO.ResultatRenion.AjouterResultatRenionReqDto;
import bouda.med.company.DTO.ResultatRenion.ModifierResultatRenionReqDto;
import bouda.med.company.DTO.ResultatRenion.ResultatRenionResDto;
import bouda.med.company.dao.ResultatRenionDao;
import bouda.med.company.dao.DemandeEnDao;
import bouda.med.company.models.*;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Date;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class ResultatRenionServiceImpl implements ResultatRenionService {

    private final ResultatRenionDao resultatRenionDao;
    private final DemandeEnDao demandeEnDao;

    public ResultatRenionServiceImpl(ResultatRenionDao resultatRenionDao,
                                   DemandeEnDao demandeEnDao) {
        this.resultatRenionDao = resultatRenionDao;
        this.demandeEnDao = demandeEnDao;
    }

    @Override
    public ResultatRenionResDto createResultatRenion(AjouterResultatRenionReqDto resultatDto) {
        DemandeEn demande = demandeEnDao.findById(resultatDto.getDemandeId())
                .orElseThrow(() -> new RuntimeException("Demande not found with id: " + resultatDto.getDemandeId()));
        
        ResultatRenion resultat = ResultatRenion.builder()
                .id(UUID.randomUUID().toString())
                .title(resultatDto.getTitle())
                .description(resultatDto.getDescription())
                .dateStart(resultatDto.getDateStart())
                .dateEnd(resultatDto.getDateEnd())
                .resDemande(demande)
                .build();
        
        ResultatRenion savedResultat = resultatRenionDao.save(resultat);
        return mapToDto(savedResultat);
    }

    @Override
    public ResultatRenionResDto updateResultatRenion(String id, ModifierResultatRenionReqDto resultatDto) {
        ResultatRenion existingResultat = resultatRenionDao.findById(id)
                .orElseThrow(() -> new RuntimeException("ResultatRenion not found with id: " + id));

        if (resultatDto.getDemandeId() != null) {
            DemandeEn demande = demandeEnDao.findById(resultatDto.getDemandeId())
                    .orElseThrow(() -> new RuntimeException("Demande not found with id: " + resultatDto.getDemandeId()));
            existingResultat.setResDemande(demande);
        }

        existingResultat.setTitle(resultatDto.getTitle());
        existingResultat.setDescription(resultatDto.getDescription());
        existingResultat.setDateStart(resultatDto.getDateStart());
        existingResultat.setDateEnd(resultatDto.getDateEnd());
        
        ResultatRenion updatedResultat = resultatRenionDao.save(existingResultat);
        return mapToDto(updatedResultat);
    }

    @Override
    public void deleteResultatRenion(String id) {
        if (!resultatRenionDao.existsById(id)) {
            throw new RuntimeException("ResultatRenion not found with id: " + id);
        }
        resultatRenionDao.deleteById(id);
    }

    @Override
    public ResultatRenionResDto getResultatRenionById(String id) {
        return resultatRenionDao.findById(id)
                .map(this::mapToDto)
                .orElseThrow(() -> new RuntimeException("ResultatRenion not found with id: " + id));
    }

    @Override
    public List<ResultatRenionResDto> getAllResultatRenions() {
        return resultatRenionDao.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public Page<ResultatRenionResDto> getAllResultatRenions(Pageable pageable) {
        return resultatRenionDao.findAll(pageable)
                .map(this::mapToDto);
    }

    @Override
    public List<ResultatRenionResDto> getResultatRenionsByDemande(String demandeId) {
        return resultatRenionDao.findByResDemandeId(demandeId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<ResultatRenionResDto> getResultatRenionsByDateRange(Date startDate, Date endDate) {
        return resultatRenionDao.findByDateStartBetween(startDate, endDate).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<ResultatRenionResDto> searchResultatRenionsByTitle(String title) {
        return resultatRenionDao.findByTitleContainingIgnoreCase(title).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    private ResultatRenionResDto mapToDto(ResultatRenion resultat) {
        return ResultatRenionResDto.builder()
                .id(resultat.getId())
                .title(resultat.getTitle())
                .description(resultat.getDescription())
                .dateStart(resultat.getDateStart())
                .dateEnd(resultat.getDateEnd())
                .demandeId(resultat.getResDemande() != null ? resultat.getResDemande().getId() : null)
                .demandeTitre(resultat.getResDemande() != null ? resultat.getResDemande().getTitre() : null)
                .mecanismSuivreIds(resultat.getMecanismSuivres() != null ?
                    resultat.getMecanismSuivres().stream()
                        .map(m -> m.toString()) // Adapter selon le type de mecanismSuivres
                        .collect(Collectors.toList()) : null)
                .build();
    }
}
