package bouda.med.company.DTO.ModulesDTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;

import bouda.med.company.DTO.projet.ProjectResDto;
import bouda.med.company.DTO.certificat.ModuleCertificateDTO;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ModulesWithCertificateDto {
    // Basic module information
    private String id;
    private String name;
    private String description;
    private Date start_date;
    private Date end_date;
    private Double note_mo;
    private String responsable;
    private String project_name;
    private ProjectResDto project;
    
    // Certificate validation information
    private Boolean hasCertificate; // Indicates if user has a valid certificate for this module
    private ModuleCertificateDTO certificateInfo; // Certificate details if exists, null otherwise
}