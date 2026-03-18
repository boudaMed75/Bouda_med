package bouda.med.company.services.auth;

import lombok.Builder;
import lombok.Data;

import java.util.Date;

/**
 * DTO contenant les informations du projet dont l'utilisateur est chef
 */
@Data
@Builder
public class ChefDeProjetInfo {
    private String projectId;
    private String projectName;
    private Date dateFin;
}
