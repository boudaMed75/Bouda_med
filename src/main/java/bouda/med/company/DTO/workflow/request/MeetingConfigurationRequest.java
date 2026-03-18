package bouda.med.company.DTO.workflow.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * Request DTO for meeting configuration
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MeetingConfigurationRequest {

    @Min(value = 1, message = "Le jour du mois doit être entre 1 et 31")
    @Max(value = 31, message = "Le jour du mois doit être entre 1 et 31")
    private Integer dayOfMonth;

    @NotNull(message = "L'heure de la réunion est requise")
    @Pattern(regexp = "^([01]?[0-9]|2[0-3]):[0-5][0-9]$", message = "Format d'heure invalide (HH:mm)")
    private String time;
}
