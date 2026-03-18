package bouda.med.company.DTO.workflow.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;

/**
 * Request DTO for manager designation
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ManagerDesignationRequest {

    @NotBlank(message = "L'ID du chef de projet est requis")
    private String managerId;
}
