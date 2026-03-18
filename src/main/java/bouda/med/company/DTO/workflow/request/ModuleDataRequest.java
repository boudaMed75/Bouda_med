package bouda.med.company.DTO.workflow.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotBlank;
import java.util.Date;
import java.util.List;

/**
 * Request DTO for adding modules
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ModuleDataRequest {

    @NotEmpty(message = "Au moins un module est requis")
    @Valid
    private List<ModuleInfo> modules;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ModuleInfo {

        @NotBlank(message = "Le nom du module est requis")
        private String name;

        private String description;

        private String type;

        @Valid
        private List<SubModuleInfo> sousModules;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SubModuleInfo {

        @NotBlank(message = "Le nom du sous-module est requis")
        private String name;

        private String description;

        private Date startDate;

        private Date endDate;
    }
}
