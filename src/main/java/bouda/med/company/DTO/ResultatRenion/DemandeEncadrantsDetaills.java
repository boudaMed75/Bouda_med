package bouda.med.company.DTO.ResultatRenion;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import bouda.med.company.DTO.DemandeEn.DemandeResDto;
import bouda.med.company.DTO.Renion.RenionResDto;
import bouda.med.company.DTO.projet.ProjectResDto;
import bouda.med.company.models.DemandeEn;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder

public class DemandeEncadrantsDetaills {

    private RenionResDto renion;
    private ModulesRes module;
    private DemandeResDto demande;
    private List<ResultatRenionResDto> resultatAttebdus;

    public DemandeEncadrantsDetaills(DemandeEn demandeEn) {
        this.renion = RenionResDto.builder()
                .id(demandeEn.getDemandeRenion().getId())
                .titre(demandeEn.getDemandeRenion().getTitre())

                .date(java.sql.Date.valueOf(demandeEn.getDemandeRenion().getDate()))
                .heure(demandeEn.getDemandeRenion().getDateHeure())

                .build();

        this.module = ModulesRes.builder()
                .id(demandeEn.getDemandedModel().getId())
                .name(demandeEn.getDemandedModel().getName())
                .description(demandeEn.getDemandedModel().getDescription())
                .start_date(demandeEn.getDemandedModel().getStart_date())
                .end_date(demandeEn.getDemandedModel().getEnd_date())
                .note_mo(demandeEn.getDemandedModel().getNote_mo())
                .responsable(demandeEn.getDemandedModel().getEncadrant().getNom() + " "
                        + demandeEn.getDemandedModel().getEncadrant().getPrenom())
                .project_name(demandeEn.getDemandedModel().getProjet().getName())
                .build();

        this.demande = DemandeResDto.builder()
                .id(demandeEn.getId())
                .titre(demandeEn.getTitre())
                .description(demandeEn.getDescription())
                .dateDemande(demandeEn.getDateDemande())
                .acceptation(demandeEn.getAcceptation())
                .dateAcceptation(demandeEn.getDateAcceptation())
                .renionId(demandeEn.getDemandeRenion() != null ? demandeEn.getDemandeRenion().getId() : null)
                .moduleId(demandeEn.getDemandedModel() != null ? demandeEn.getDemandedModel().getId() : null)
                .build();

        this.resultatAttebdus = demandeEn.getResultatRenions().stream()
                .map(el -> ResultatRenionResDto.builder()

                        .id(el.getId())
                        .title(el.getTitle())
                        .description(el.getDescription())
                        .dateStart(el.getDateStart())
                        .dateEnd(el.getDateEnd())
                        .build())
                .collect(Collectors.toList());

    }

}

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
class ModulesRes {
    private String id;
    private String name;
    private String description;
    private Date start_date;
    private Date end_date;
    private Double note_mo;
    private String responsable;
    private String project_name;

    private ProjectResDto project;

    private List<DemandeResDto> demandeEns;

}
