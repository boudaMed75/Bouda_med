package bouda.med.company.DTO.Renion;



import java.time.LocalTime;
import java.util.Date;

import lombok.Data;

@Data
public class ReporterRenionDto {
    private Date nouvelleDate;
    private LocalTime nouvelleHeure;
    private String nouveauLieu; // Optionnel
    private String motifReport;
    private boolean reinitialiserParticipants; // Pour remettre les statuts à "EN_ATTENTE"
}