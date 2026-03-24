package bouda.med.company.services.ProjetService;

import java.util.List;

import bouda.med.company.DTO.projet.ProjetRequestDto;
import bouda.med.company.DTO.projet.ProjetResponseDto;
import bouda.med.company.models.Projet;

public interface ProjetService {
    ProjetResponseDto createProjet(ProjetRequestDto request);
    ProjetResponseDto updateProjet(String id, ProjetRequestDto request);
    void deleteProjet(String id);
    ProjetResponseDto getProjetById(String id);
    List<ProjetResponseDto> getAllProjets();
    List<ProjetResponseDto> getProjetsByChefId(String chefId);
    List<ProjetResponseDto> getActiveProjets(boolean isActive);
    ProjetResponseDto convertToResponseDto(Projet projet);
}
