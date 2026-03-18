package bouda.med.company.DTO.workflow.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

/**
 * Request DTO for supervisor assignments
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SupervisorAssignmentRequest {

    @NotEmpty(message = "Au moins une affectation est requise")
    @Valid
    private List<Assignment> assignments;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Assignment {

        @NotBlank(message = "L'ID du module est requis")
        private String moduleId;

        @NotBlank(message = "L'ID de l'encadrant est requis")
        private String supervisorId;
    }
}
