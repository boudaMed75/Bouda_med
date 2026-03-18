package bouda.med.company.DTO.ObjectifRenion;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ObjectifEchecDto {
    private AjouterObjectifReqDto donnees; // Les données envoyées qui ont échoué
    private String erreur;                 // Le message d'erreur
}
