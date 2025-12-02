package bouda.med.company.DTO.seance;

import bouda.med.company.models.Seance;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalTime;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SeanceResponseDto {
    
    private String id;
    private LocalTime heureDebut;
    private LocalTime heureFin;
    private Seance.JourSemaine jourSemaine;
    private Date dateSeance;
    private Seance.StatusSeance statusSeance;
    private String salle;
    private String notes;
    private Integer dureeMinutes;
    
    // Informations sur le module associé
    private String moduleId;
    private String moduleName;
    private String moduleDescription;
    
    // Informations sur le projet
    private String projectId;
    private String projectName;
    private Boolean projectIsActive;
    
    // Informations sur l'emploi du temps
    private String emploiDuTempsId;
    private String emploiDuTempsNom;
    private Date emploiDuTempsDateDebut;
    private Date emploiDuTempsDateFin;
    private Boolean emploiDuTempsEstActif;
    
    // Informations calculées
    private Boolean estEnCours;
    private Boolean estAujourdhui;
    private Double dureeEnHeures;
    
    /**
     * Convertit une entité Seance en DTO
     */
    public static SeanceResponseDto fromEntity(Seance seance) {
        if (seance == null) {
            return null;
        }
        
        SeanceResponseDto dto = SeanceResponseDto.builder()
                .id(seance.getId())
                .heureDebut(seance.getHeureDebut())
                .heureFin(seance.getHeureFin())
                .jourSemaine(seance.getJourSemaine())
                .dateSeance(seance.getDateSeance())
                .statusSeance(seance.getStatusSeance())
                .salle(seance.getSalle())
                .notes(seance.getNotes())
                .dureeMinutes(seance.getDureeMinutes())
                .estEnCours(seance.estEnCours())
                .estAujourdhui(seance.estAujourdhui())
                .dureeEnHeures(seance.getDureeEnHeures())
                .build();
        
        // Informations sur le module
        if (seance.getModule() != null) {
            dto.setModuleId(seance.getModule().getId());
            dto.setModuleName(seance.getModule().getName());
            dto.setModuleDescription(seance.getModule().getDescription());
            
            // Informations sur le projet du module
            if (seance.getModule().getProjet() != null) {
                dto.setProjectId(seance.getModule().getProjet().getProjectID());
                dto.setProjectName(seance.getModule().getProjet().getName());
                dto.setProjectIsActive(seance.getModule().getProjet().isActive());
            }
        }
        
        // Informations sur l'emploi du temps
        if (seance.getEmploiDuTemps() != null) {
            dto.setEmploiDuTempsId(seance.getEmploiDuTemps().getId());
            dto.setEmploiDuTempsNom(seance.getEmploiDuTemps().getNom());
            dto.setEmploiDuTempsDateDebut(seance.getEmploiDuTemps().getDateDebut());
            dto.setEmploiDuTempsDateFin(seance.getEmploiDuTemps().getDateFin());
            dto.setEmploiDuTempsEstActif(seance.getEmploiDuTemps().getEstActif());
        }
        
        return dto;
    }
}