package bouda.med.company.encadrantsServices.health.sousmodule;

import java.util.List;

import bouda.med.company.encadrantsServices.health.sousmodule.dto.SousModuleHealthDto;

public interface EncadrantSousModuleHealthService {
    
    /**
     * Retrieves the health status of all active Sous-Modules for a given project,
     * considering only the modules where the currently authenticated user is the encadrant.
     *
     * @param projectId The ID of the current project.
     * @return A list of health DTOs representing the state of each sous-module.
     */
    List<SousModuleHealthDto> getSousModuleHealthByProject(String projectId);

    /**
     * Retrieves the health status of a specific Sous-Module by its ID,
     * ensuring that the requesting encadrant has access to it.
     *
     * @param sousModuleId The ID of the sous-module.
     * @return A health DTO representing the state of the sous-module.
     */
    SousModuleHealthDto getSousModuleHealthById(String sousModuleId);
}
