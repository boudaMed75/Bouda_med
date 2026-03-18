package bouda.med.company.DTO.workflow.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Date;

/**
 * Request DTO for project initialization
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectDataRequest {

    @NotBlank(message = "Le nom du projet est requis")
    private String name;

    private String description;

    private String vision;

    private String objectifsGlobaux;

    @NotNull(message = "La date de début est requise")
    private Date dateDebut;

    @NotNull(message = "La date de fin est requise")
    private Date dateFin;

    private String renionId;
}
