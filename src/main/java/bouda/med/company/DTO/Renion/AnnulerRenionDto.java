package bouda.med.company.DTO.Renion;

import lombok.Data;

@Data
public class AnnulerRenionDto {
    private String motifAnnulation;
    private boolean notifierParticipants;
}
