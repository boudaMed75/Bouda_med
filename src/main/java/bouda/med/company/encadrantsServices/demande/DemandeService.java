package bouda.med.company.encadrantsServices.demande;


import bouda.med.company.dao.DemandeEnDao;
import bouda.med.company.dao.ModulesDao;
import bouda.med.company.dao.RenionDao;
import bouda.med.company.exception.UnauthorizedOperationException;
import bouda.med.company.DTO.ResultatRenion.DemandeEncadrantsDetaills;
import bouda.med.company.DTO.encadrantDemandeDto.*;

import bouda.med.company.models.DemandeEn;
import bouda.med.company.models.Modules;
import bouda.med.company.models.Renion;
import bouda.med.company.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DemandeService {

    private final DemandeEnDao demandeRepository;
    private final ModulesDao moduleRepository;
    private final RenionDao renionRepository;

    private final SecurityUtils securityUtils;

    // Créer une demande (avec ou sans réunion)
    public DemandeResponseDTO createDemande(DemandeRequestDTO demandeDTO) {

        System.out.println("create demande en");
        DemandeEn demande = new DemandeEn();
        demande.setTitre(demandeDTO.getTitre());
        demande.setDescription(demandeDTO.getDescription());
        demande.setTypeDemande(demandeDTO.getTypeDemande());
        demande.setDateDemande(LocalDate.now());
        demande.setAcceptation(null);
        

       

        Modules module = moduleRepository.findById(demandeDTO.getModuleId())
                .orElseThrow(() -> new RuntimeException("Module non trouvé"));
        demande.setDemandedModel(module);

        // Gérer la réunion si fournie
        
            Renion renion = renionRepository.findById(demandeDTO.getRenionId())
                    .orElseThrow(() -> new RuntimeException("Réunion non trouvée"));
            demande.setDemandeRenion(renion);
     

        DemandeEn savedDemande = demandeRepository.save(demande);
        return mapToResponseDTO(savedDemande);
    }

    // Récupérer toutes les demandes
    public List<DemandeResponseDTO> getAllDemandes() {
        return demandeRepository.findAll().stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    // Récupérer les demandes acceptées
    public List<DemandeResponseDTO> getAcceptedDemandes() {
        return demandeRepository.findByAcceptationIsFalse().stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    // Accepter une demande
    public DemandeResponseDTO acceptDemande(String demandeId) {


        DemandeEn demande = demandeRepository.findById(demandeId)
                .orElseThrow(() -> new RuntimeException("Demande non trouvée"));


        if(!demande.getDemandeRenion().getProjetRenion().getChef().getId().equals(securityUtils.getCurrentUserId().get())){
            throw new UnauthorizedOperationException("vous avez pas acces a acccepter ou refuse");
        }
        
        demande.setAcceptation(true);
        demande.setDateAcceptation(LocalDate.now());
        
        DemandeEn updatedDemande = demandeRepository.save(demande);
        return mapToResponseDTO(updatedDemande);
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


    public List<DemandeResponseDTO> getByRenionId(String renionId) {

        System.out.println(renionId);
        System.out.println(securityUtils.getCurrentUserIdOrThrow());

        System.out.println(demandeRepository.findByReunionIdAndEncadrantId(renionId, securityUtils.getCurrentUserIdOrThrow()).size());
        return demandeRepository.findByReunionAndEncadrantNative(renionId,securityUtils.getCurrentUserIdOrThrow()).stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }  


    public DemandeEncadrantsDetaills getDemandeDetails(String demandeId) {
        DemandeEn demande = demandeRepository.findById(demandeId)
                .orElseThrow(() -> new RuntimeException("Demande non trouvée"));
        return new DemandeEncadrantsDetaills(demande);
    }

    // Récupérer toutes les demandes de l'utilisateur connecté
    public List<DemandeResponseDTO> getAllDemandesByCurrentUser() {
        String currentUserId = securityUtils.getCurrentUserIdOrThrow();
        return demandeRepository.findAllByCurrentUser(currentUserId).stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    // Récupérer les demandes acceptées de l'utilisateur connecté
    public List<DemandeResponseDTO> getAcceptedDemandesByCurrentUser() {
        String currentUserId = securityUtils.getCurrentUserIdOrThrow();
        return demandeRepository.findByCurrentUserAndStatus(currentUserId, true).stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    // Récupérer les demandes refusées de l'utilisateur connecté
    public List<DemandeResponseDTO> getRejectedDemandesByCurrentUser() {
        String currentUserId = securityUtils.getCurrentUserIdOrThrow();
        return demandeRepository.findByCurrentUserAndStatus(currentUserId, false).stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    // Récupérer les demandes en cours de l'utilisateur connecté
    public List<DemandeResponseDTO> getPendingDemandesByCurrentUser() {
        String currentUserId = securityUtils.getCurrentUserIdOrThrow();
        return demandeRepository.findPendingByCurrentUser(currentUserId).stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    // Récupérer les demandes par module
    public List<DemandeResponseDTO> getDemandesByModule(String moduleId) {
        String currentUserId = securityUtils.getCurrentUserIdOrThrow();
        return demandeRepository.findByModuleIdAndCurrentUser(moduleId, currentUserId).stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    // Récupérer les demandes groupées par modules
    public Map<String, List<DemandeResponseDTO>> getDemandesGroupedByModule() {
        String currentUserId = securityUtils.getCurrentUserIdOrThrow();
        List<DemandeEn> demandes = demandeRepository.findAllByCurrentUserGroupedByModule(currentUserId);
        
        return demandes.stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.groupingBy(
                    DemandeResponseDTO::getModuleNom,
                    Collectors.toList()
                ));
    }

    // Récupérer les demandes groupées par modules et projets
    public Map<String, Map<String, List<DemandeResponseDTO>>> getDemandesGroupedByModuleAndProject() {
        String currentUserId = securityUtils.getCurrentUserIdOrThrow();
        List<DemandeEn> demandes = demandeRepository.findAllByCurrentUserGroupedByModuleAndProject(currentUserId);
        
        return demandes.stream()
                .collect(Collectors.groupingBy(
                    demande -> demande.getDemandedModel().getProjet().getName(),
                    Collectors.groupingBy(
                        demande -> demande.getDemandedModel().getName(),
                        Collectors.mapping(this::mapToResponseDTO, Collectors.toList())
                    )
                ));
    }
    
    
    
}
