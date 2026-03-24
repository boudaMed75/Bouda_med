package bouda.med.company.services.encadrants;


import java.util.List;

import bouda.med.company.DTO.encadrants.EncadrantRequestDTO;
import bouda.med.company.DTO.encadrants.EncadrantResponseDTO;

public interface EncadrantService {
    EncadrantResponseDTO createEncadrant(EncadrantRequestDTO encadrantRequest);
    List<EncadrantResponseDTO> getAllEncadrants();
    EncadrantResponseDTO getEncadrantById(String id);
    EncadrantResponseDTO updateEncadrant(String id, EncadrantRequestDTO encadrantRequest);
    void deleteEncadrant(String id);
    String resetPassword(String id);
    String generateRandomPassword();
}
