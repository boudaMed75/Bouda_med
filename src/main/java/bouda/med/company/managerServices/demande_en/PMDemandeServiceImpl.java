package bouda.med.company.managerServices.demande_en;

import bouda.med.company.DTO.ResultatRenion.DemandeEncadrantsDetaills;
import bouda.med.company.DTO.encadrantDemandeDto.DemandeResponseDTO;
import bouda.med.company.dao.DemandeEnDao;
import bouda.med.company.exception.UnauthorizedOperationException;
import bouda.med.company.models.DemandeEn;
import bouda.med.company.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class PMDemandeServiceImpl implements PMDemandeService {

    private final DemandeEnDao demandeRepository;
    private final SecurityUtils securityUtils;

    @Override
    @Transactional(readOnly = true)
    public List<DemandeResponseDTO> getAllDemandes() {
        String pmId = securityUtils.getCurrentUserIdOrThrow();
        return demandeRepository.findAllByChefId(pmId).stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<DemandeResponseDTO> getAcceptedDemandes() {
        String pmId = securityUtils.getCurrentUserIdOrThrow();
        return demandeRepository.findByChefIdAndStatus(pmId, true).stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<DemandeResponseDTO> getRejectedDemandes() {
        String pmId = securityUtils.getCurrentUserIdOrThrow();
        return demandeRepository.findByChefIdAndStatus(pmId, false).stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<DemandeResponseDTO> getPendingDemandes() {
        String pmId = securityUtils.getCurrentUserIdOrThrow();
        return demandeRepository.findPendingByChefId(pmId).stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public DemandeResponseDTO acceptDemande(String demandeId) {
        DemandeEn demande = demandeRepository.findById(demandeId)
                .orElseThrow(() -> new RuntimeException("Demande non trouvée"));

        verifyAccess(demande);

        demande.setAcceptation(true);
        demande.setDateAcceptation(LocalDate.now());

        DemandeEn updatedDemande = demandeRepository.save(demande);
        log.info("Demande {} acceptée par le PM {}", demandeId, securityUtils.getCurrentUserIdOrThrow());
        return mapToResponseDTO(updatedDemande);
    }

    @Override
    public DemandeResponseDTO rejectDemande(String demandeId) {
        DemandeEn demande = demandeRepository.findById(demandeId)
                .orElseThrow(() -> new RuntimeException("Demande non trouvée"));

        verifyAccess(demande);

        demande.setAcceptation(false);
        demande.setDateAcceptation(LocalDate.now()); // On utilise le même champ pour tracer la décision

        DemandeEn updatedDemande = demandeRepository.save(demande);
        log.info("Demande {} refusée par le PM {}", demandeId, securityUtils.getCurrentUserIdOrThrow());
        return mapToResponseDTO(updatedDemande);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DemandeResponseDTO> getByRenionId(String renionId) {
        String pmId = securityUtils.getCurrentUserIdOrThrow();
        return demandeRepository.findByReunionIdAndChefId(renionId, pmId).stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public DemandeEncadrantsDetaills getDemandeDetails(String demandeId) {
        DemandeEn demande = demandeRepository.findById(demandeId)
                .orElseThrow(() -> new RuntimeException("Demande non trouvée"));

        verifyAccess(demande);

        return new DemandeEncadrantsDetaills(demande);
    }

    /**
     * Vérifie que l'utilisateur actuel est bien le chef de projet associé à la
     * demande.
     */
    private void verifyAccess(DemandeEn demande) {
        String currentUserId = securityUtils.getCurrentUserIdOrThrow();

        if (demande.getDemandeRenion() == null ||
                demande.getDemandeRenion().getProjetRenion() == null ||
                demande.getDemandeRenion().getProjetRenion().getChef() == null) {
            throw new UnauthorizedOperationException(
                    "Cette demande n'est pas correctement liée à un projet ou à un chef de projet.");
        }

        if (!demande.getDemandeRenion().getProjetRenion().getChef().getId().equals(currentUserId)) {
            throw new UnauthorizedOperationException(
                    "Accès refusé. Vous n'êtes pas le chef de projet associé à cette demande.");
        }
    }

    private DemandeResponseDTO mapToResponseDTO(DemandeEn demande) {
        return DemandeResponseDTO.builder()
                .id(demande.getId())
                .titre(demande.getTitre())
                .description(demande.getDescription())
                .dateDemande(demande.getDateDemande())
                .acceptation(demande.getAcceptation())
                .dateAcceptation(demande.getDateAcceptation())
                .typeDemande(demande.getTypeDemande())
                .moduleNom(demande.getDemandedModel() != null ? demande.getDemandedModel().getName() : null)
                .renionNom(demande.getDemandeRenion() != null ? demande.getDemandeRenion().getTitre() : null)
                .build();
    }
}
