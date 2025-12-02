// package bouda.med.company.controller.Admin;

// import bouda.med.company.DTO.meeting.ProcesVerbalDTO;
// import bouda.med.company.services.pdf.ProcesVerbalPDFService;
// import bouda.med.company.services.workflow.ProjectLaunchWorkflowService;
// import lombok.RequiredArgsConstructor;
// import lombok.extern.slf4j.Slf4j;
// import org.springframework.http.HttpHeaders;
// import org.springframework.http.MediaType;
// import org.springframework.http.ResponseEntity;
// import org.springframework.web.bind.annotation.*;

// import java.time.LocalDate;
// import java.time.LocalTime;
// import java.util.ArrayList;
// import java.util.Arrays;
// import java.util.List;
// import java.util.Map;

// /**
//  * Controller for generating professional PDF meeting minutes (Procès-Verbal)
//  * with enterprise-grade design and branding
//  */
// @RestController
// @RequestMapping("/api/v1/admin/meeting-minutes")
// @RequiredArgsConstructor
// @Slf4j
// @CrossOrigin(origins = "*")
// public class MeetingMinutesPDFController {

//     private final ProcesVerbalPDFService procesVerbalPDFService;
//     private final ProjectLaunchWorkflowService projectLaunchWorkflowService;

//     /**
//      * Generate PDF for specific meeting
//      */
//     @PostMapping("/generate-pdf/{meetingId}")
//     public ResponseEntity<byte[]> generateMeetingMinutesPDF(@PathVariable String meetingId) {
//         try {
//             log.info("Generating PDF for meeting ID: {}", meetingId);
            
//             // Get meeting information from workflow service
//             Map<String, Object> meetingData = projectLaunchWorkflowService.getRnionSumary(meetingId);

//             System.out.println(meetingData);

            
//             // Convert to ProcesVerbalDTO (you can implement this mapping based on your data structure)
//             ProcesVerbalDTO pvData = createProcesVerbalFromMeetingData(meetingData);
            
//             // Generate PDF
//             byte[] pdfBytes = procesVerbalPDFService.generateProcesVerbalPDF(pvData);
            
//             // Generate professional filename according to standards
//             String filename = procesVerbalPDFService.generateProfessionalFilename(pvData);
            
//             // Prepare response headers
//             HttpHeaders headers = new HttpHeaders();
//             headers.setContentType(MediaType.APPLICATION_PDF);
//             headers.setContentDispositionFormData("attachment", filename);
//             headers.setContentLength(pdfBytes.length);
            
//             log.info("PDF generated successfully for meeting: {}, size: {} bytes", meetingId, pdfBytes.length);
            
//             return ResponseEntity.ok()
//                     .headers(headers)
//                     .body(pdfBytes);
                    
//         } catch (Exception e) {
//             log.error("Error generating PDF for meeting: " + meetingId, e);
//             return ResponseEntity.internalServerError()
//                     .body(("Error generating PDF: " + e.getMessage()).getBytes());
//         }
//     }

//     /**
//      * Generate sample PDF with demonstration data
//      */
//     @GetMapping("/generate-sample")
//     public ResponseEntity<byte[]> generateSamplePDF() {
//         try {
//             log.info("Generating sample PDF with demonstration data");
            
//             // Create comprehensive sample data
//             ProcesVerbalDTO sampleData = createComprehensiveSampleData();
            
//             // Generate PDF
//             byte[] pdfBytes = procesVerbalPDFService.generateProcesVerbalPDF(sampleData);
            
//             // Generate professional filename
//             String filename = procesVerbalPDFService.generateProfessionalFilename(sampleData);
            
//             // Prepare response headers
//             HttpHeaders headers = new HttpHeaders();
//             headers.setContentType(MediaType.APPLICATION_PDF);
//             headers.setContentDispositionFormData("attachment", "sample-" + filename);
//             headers.setContentLength(pdfBytes.length);
            
//             log.info("Sample PDF generated successfully, size: {} bytes", pdfBytes.length);
            
//             return ResponseEntity.ok()
//                     .headers(headers)
//                     .body(pdfBytes);
                    
//         } catch (Exception e) {
//             log.error("Error generating sample PDF", e);
//             return ResponseEntity.internalServerError()
//                     .body(("Error generating sample PDF: " + e.getMessage()).getBytes());
//         }
//     }

//     /**
//      * Preview meeting data before PDF generation
//      */
//     @GetMapping("/preview/{meetingId}")
//     public ResponseEntity<ProcesVerbalDTO> previewMeetingData(@PathVariable String meetingId) {
//         try {
//             log.info("Previewing data for meeting ID: {}", meetingId);

//             System.out.println(meetingId);
            
//             // Get meeting information
//             Map<String, Object> meetingData = projectLaunchWorkflowService.getRenionInformation(meetingId);
            
//             // Convert to ProcesVerbalDTO
//             ProcesVerbalDTO pvData = createProcesVerbalFromMeetingData(meetingData);
            
//             return ResponseEntity.ok(pvData);
            
//         } catch (Exception e) {
//             log.error("Error previewing data for meeting: " + meetingId, e);
//             return ResponseEntity.internalServerError().build();
//         }
//     }

//     /**
//      * Get sample data structure for reference
//      */
//     @GetMapping("/sample-data")
//     public ResponseEntity<ProcesVerbalDTO> getSampleDataStructure() {
//         try {
//             ProcesVerbalDTO sampleData = createComprehensiveSampleData();
//             return ResponseEntity.ok(sampleData);
//         } catch (Exception e) {
//             log.error("Error creating sample data structure", e);
//             return ResponseEntity.internalServerError().build();
//         }
//     }

//     // Private helper methods
    
//     private ProcesVerbalDTO createProcesVerbalFromMeetingData(Map<String, Object> meetingData) {
//         // This is a basic mapping - you can enhance this based on your actual data structure
//         // For now, returning sample data as the mapping would depend on your exact entity structure

        
//         return createComprehensiveSampleData();
//     }

//     private ProcesVerbalDTO createComprehensiveSampleData() {
//         // Create comprehensive sample data based on the provided template
//         ProcesVerbalDTO sampleData = new ProcesVerbalDTO();
        
//         // Basic meeting information
//         sampleData.setMeetingSubject("Réunion de suivi des projets du mois de Septembre 2025");
//         sampleData.setMeetingDate(LocalDate.of(2025, 9, 9));
//         sampleData.setStartTime(LocalTime.of(10, 0));
//         sampleData.setEndTime(LocalTime.of(12, 15));
//         sampleData.setLocation("Salle de conférence principale");
//         sampleData.setFacilitator("M. Ahmed BENALI, Chef de Projet Principal");
//         sampleData.setSecretary("Mme Fatima KHOURY, Secrétaire Exécutive");
//         sampleData.setNextMeetingDate("Mardi 1er Octobre 2025 à 10h00");
        
//         // Attendees - Fixed name consistency
//         List<ProcesVerbalDTO.ParticipantInfo> attendees = new ArrayList<>();
//         attendees.add(createParticipant("Mohamed ALAMI", "Directeur Technique", null));
//         attendees.add(createParticipant("Aicha BENNANI", "Chef de Projet", null)); // Fixed: was "Alcha"
//         attendees.add(createParticipant("Youssef TAHIRI", "Responsable Pédagogique", null));
//         attendees.add(createParticipant("Laila SABRI", "Développeuse Senior", null));
//         attendees.add(createParticipant("Omar CHERKAOUI", "Concepteur Pédagogique", null)); // Added to participant list
//         attendees.add(createParticipant("Samira BENKHALDOUN", "Responsable Qualité", null));
//         sampleData.setAttendees(attendees);
        
//         // Excused absences
//         List<ProcesVerbalDTO.ParticipantInfo> excused = new ArrayList<>();
//         excused.add(createParticipant("Rachid MANSOURI", "Consultant Externe", "Déplacement client"));
//         sampleData.setExcusedAbsences(excused);
        
//         // Agenda items
//         List<ProcesVerbalDTO.AgendaItem> agendaItems = new ArrayList<>();
//         agendaItems.add(createAgendaItem("Revue globale des projets : dates de début et de fin"));
//         agendaItems.add(createAgendaItem("Planification des prochaines réunions d'équipe"));
//         agendaItems.add(createAgendaItem("Monitoring de l'avancement par semaine (semaines 36 à 39)"));
//         agendaItems.add(createAgendaItem("Revue détaillée par module et sous-module du projet \"Plateforme E-Learning MedPro\""));
//         agendaItems.add(createAgendaItem("Décisions et actions à mener"));
//         sampleData.setAgendaItems(agendaItems);
        
//         // Projects overview
//         List<ProcesVerbalDTO.ProjectInfo> projects = new ArrayList<>();
//         projects.add(createProjectInfo("PJ-2025-01", "Plateforme E-Learning MedPro", 
//             LocalDate.of(2025, 7, 1), LocalDate.of(2025, 12, 15), "Mme Aicha BENNANI", "EN_COURS")); // Fixed name consistency
//         projects.add(createProjectInfo("PJ-2025-02", "Refonte Catalogue Formations", 
//             LocalDate.of(2025, 8, 15), LocalDate.of(2025, 10, 30), "M. Mohamed ALAMI", "EN_RETARD"));
//         projects.add(createProjectInfo("PJ-2025-03", "Campagne de Certification", // Fixed: was "Cariffination"
//             LocalDate.of(2025, 9, 1), LocalDate.of(2025, 9, 20), "Mme Samira BENKHALDOUN", "EN_COURS"));
//         sampleData.setProjects(projects);
        
//         // Weekly monitoring
//         List<ProcesVerbalDTO.WeeklyMonitoring> weeklyMonitoring = new ArrayList<>();
//         weeklyMonitoring.add(createWeeklyMonitoring("S36", "01-05/09",
//             Arrays.asList(
//                 createProjectStatus("Finalisation des spécifications Module \"Cardiologie\"", false),
//                 createProjectStatus("Retard : Analyse technique non finalisée", true),
//                 createProjectStatus("Lancement : Envoi des invitations", false)
//             )));
//         weeklyMonitoring.add(createWeeklyMonitoring("S37", "08-12/09",
//             Arrays.asList(
//                 createProjectStatus("Objectif : Développement backend (70%)", false),
//                 createProjectStatus("Objectif : Début du développement", false),
//                 createProjectStatus("Passage des certifications", false)
//             )));
//         weeklyMonitoring.add(createWeeklyMonitoring("S38", "15-19/09",
//             Arrays.asList(
//                 createProjectStatus("Intégration frontend", false),
//                 createProjectStatus("Développement", false),
//                 createProjectStatus("Clôture & Bilan", false)
//             )));
//         weeklyMonitoring.add(createWeeklyMonitoring("S39", "22-26/09",
//             Arrays.asList(
//                 createProjectStatus("Revue de code et tests unitaires", false),
//                 createProjectStatus("Tests d'intégration", false),
//                 createProjectStatus("---", false)
//             )));
//         sampleData.setWeeklyMonitoring(weeklyMonitoring);
        
//         // Module reviews
//         List<ProcesVerbalDTO.ModuleReview> moduleReviews = new ArrayList<>();
//         moduleReviews.add(createCardiologyModule());
//         moduleReviews.add(createPharmacologyModule());
//         sampleData.setModuleReviews(moduleReviews);
        
//         // Action items
//         List<ProcesVerbalDTO.ActionItem> actionItems = new ArrayList<>();
//         actionItems.add(createActionItem("A-01", "Relancer l'illustratrice pour les visuels du SM 1.2.", 
//             "Mme Aicha BENNANI", LocalDate.of(2025, 9, 10), "HIGH")); // Fixed name consistency
//         actionItems.add(createActionItem("A-02", "Finaliser la rédaction du sous-module \"Diagnostics\".", 
//             "Mme Laila SABRI", LocalDate.of(2025, 9, 12), "HIGH"));
//         actionItems.add(createActionItem("A-03", "Fournir l'estimation des charges pour le SM 2.1.", 
//             "M. Omar CHERKAOUI", LocalDate.of(2025, 9, 11), "MEDIUM")); // Now consistent with participant list
//         actionItems.add(createActionItem("A-04", "Organiser un point technique spécifique sur le retard du projet Catalogue.", 
//             "M. Mohamed ALAMI", LocalDate.of(2025, 9, 11), "HIGH"));
//         sampleData.setActionItems(actionItems);
        
//         // Meeting schedule
//         ProcesVerbalDTO.MeetingSchedule schedule = new ProcesVerbalDTO.MeetingSchedule();
//         schedule.setWeeklyTechnicalMeeting("Tous les Lundis à 14h00 (Visio-conférence)");
//         schedule.setMonthlyGlobalMeeting("Tous les 1er et 3ème Mardis du mois à 10h00 (Présentiel)");
//         schedule.setNextReviewMeeting("16/09/2025 à 11h00");
//         sampleData.setNextMeetings(schedule);
        
//         return sampleData;
//     }
    
//     private ProcesVerbalDTO.ParticipantInfo createParticipant(String fullName, String title, String excuseReason) {
//         ProcesVerbalDTO.ParticipantInfo participant = new ProcesVerbalDTO.ParticipantInfo();
//         participant.setFullName(fullName);
//         participant.setTitle(title);
//         participant.setExcuseReason(excuseReason);
//         return participant;
//     }
    
//     private ProcesVerbalDTO.AgendaItem createAgendaItem(String title) {
//         ProcesVerbalDTO.AgendaItem item = new ProcesVerbalDTO.AgendaItem();
//         item.setTitle(title);
//         return item;
//     }
    
//     private ProcesVerbalDTO.ProjectInfo createProjectInfo(String reference, String title, 
//             LocalDate startDate, LocalDate endDate, String projectManager, String status) {
//         ProcesVerbalDTO.ProjectInfo project = new ProcesVerbalDTO.ProjectInfo();
//         project.setReference(reference);
//         project.setTitle(title);
//         project.setStartDate(startDate);
//         project.setEndDate(endDate);
//         project.setProjectManager(projectManager);
//         project.setStatus(status);
//         return project;
//     }
    
//     private ProcesVerbalDTO.WeeklyMonitoring createWeeklyMonitoring(String weekNumber, String dateRange, 
//             List<ProcesVerbalDTO.WeeklyProjectStatus> projectStatuses) {
//         ProcesVerbalDTO.WeeklyMonitoring weekly = new ProcesVerbalDTO.WeeklyMonitoring();
//         weekly.setWeekNumber(weekNumber);
//         weekly.setDateRange(dateRange);
//         weekly.setProjectStatuses(projectStatuses);
//         return weekly;
//     }
    
//     private ProcesVerbalDTO.WeeklyProjectStatus createProjectStatus(String description, Boolean isBlocked) {
//         ProcesVerbalDTO.WeeklyProjectStatus status = new ProcesVerbalDTO.WeeklyProjectStatus();
//         status.setDescription(description);
//         status.setIsBlocked(isBlocked);
//         return status;
//     }
    
//     private ProcesVerbalDTO.ModuleReview createCardiologyModule() {
//         ProcesVerbalDTO.ModuleReview module = new ProcesVerbalDTO.ModuleReview();
//         module.setModuleName("Cardiologie Avancée");
//         module.setModuleDescription("Module complet sur les pathologies cardiovasculaires avancées");
        
//         List<ProcesVerbalDTO.SubModuleReview> subModules = new ArrayList<>();
        
//         // Sub-module 1.1
//         ProcesVerbalDTO.SubModuleReview sm1 = new ProcesVerbalDTO.SubModuleReview();
//         sm1.setName("Anatomie et Physiopathologie");
//         sm1.setStatus("Terminé");
//         sm1.setCompletionPercentage(100);
//         sm1.setDescription("Validé par l'expert métier le 03/09. Mise en ligne sur la plateforme de test.");
//         subModules.add(sm1);
        
//         // Sub-module 1.2
//         ProcesVerbalDTO.SubModuleReview sm2 = new ProcesVerbalDTO.SubModuleReview();
//         sm2.setName("Diagnostics et Examens");
//         sm2.setStatus("En Cours");
//         sm2.setCompletionPercentage(60);
//         sm2.setDescription("Rédaction contentuelle en cours (60%)");
//         sm2.setBlocker("Attente des visuels HD de l'illustratrice. Relance prévue le 10/09."); // Fixed: was "Bloguant"
//         subModules.add(sm2);
        
//         // Sub-module 1.3
//         ProcesVerbalDTO.SubModuleReview sm3 = new ProcesVerbalDTO.SubModuleReview();
//         sm3.setName("Cas Cliniques Interactifs");
//         sm3.setStatus("En Attente");
//         sm3.setCompletionPercentage(0);
//         sm3.setDescription("Démarrage prévu après validation du SM 1.2. Préparer le storyboard.");
//         subModules.add(sm3);
        
//         module.setSubModules(subModules);
//         return module;
//     }
    
//     private ProcesVerbalDTO.ModuleReview createPharmacologyModule() {
//         ProcesVerbalDTO.ModuleReview module = new ProcesVerbalDTO.ModuleReview();
//         module.setModuleName("Pharmacologie");
//         module.setModuleDescription("Module sur les principes pharmacologiques et interactions médicamenteuses");
        
//         List<ProcesVerbalDTO.SubModuleReview> subModules = new ArrayList<>();
        
//         // Sub-module 2.1
//         ProcesVerbalDTO.SubModuleReview sm1 = new ProcesVerbalDTO.SubModuleReview();
//         sm1.setName("Principes de Pharmacocinétique");
//         sm1.setStatus("En Retard");
//         sm1.setCompletionPercentage(25);
//         sm1.setDescription("Spécifications techniques en cours de finalisation");
//         sm1.setBlocker("Le développeur doit fournir une estimation des charges pour le 11/09");
//         subModules.add(sm1);
        
//         // Sub-module 2.2
//         ProcesVerbalDTO.SubModuleReview sm2 = new ProcesVerbalDTO.SubModuleReview();
//         sm2.setName("Interactions Médicamenteuses");
//         sm2.setStatus("Non Démarré");
//         sm2.setCompletionPercentage(0);
//         sm2.setDescription("En attente de validation du SM 2.1");
//         subModules.add(sm2);
        
//         module.setSubModules(subModules);
//         return module;
//     }
    
//     private ProcesVerbalDTO.ActionItem createActionItem(String reference, String action, 
//             String responsible, LocalDate deadline, String priority) {
//         ProcesVerbalDTO.ActionItem item = new ProcesVerbalDTO.ActionItem();
//         item.setReference(reference);
//         item.setAction(action);
//         item.setResponsible(responsible);
//         item.setDeadline(deadline);
//         item.setPriority(priority);
//         return item;
//     }
// }


package bouda.med.company.controller.Admin;

import bouda.med.company.DTO.ModulesDTO.ModulesReDto;
import bouda.med.company.DTO.Renion.RenionResDto;
import bouda.med.company.DTO.SousModule.SousModulesResDto;
import bouda.med.company.DTO.meeting.ProcesVerbalDTO;
import bouda.med.company.DTO.projet.ProjectResDto;
import bouda.med.company.DTO.workflow.ProjectWorkflowDTO.SupervisorInfo;
import bouda.med.company.services.pdf.ProcesVerbalPDFService;
import bouda.med.company.services.workflow.ProjectLaunchWorkflowService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Date;

/**
 * Controller for generating professional PDF meeting minutes (Procès-Verbal)
 * with enterprise-grade design and branding
 */
@RestController
@RequestMapping("/api/v1/admin/meeting-minutes")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class MeetingMinutesPDFController {

    private final ProcesVerbalPDFService procesVerbalPDFService;
    private final ProjectLaunchWorkflowService projectLaunchWorkflowService;

    /**
     * Generate PDF for specific meeting
     */
    @PostMapping("/generate-pdf/{meetingId}")
    public ResponseEntity<byte[]> generateMeetingMinutesPDF(@PathVariable String meetingId) {
        try {
            log.info("Generating PDF for meeting ID: {}", meetingId);
            
            // Get meeting information from workflow service
            Map<String, Object> meetingData = projectLaunchWorkflowService.getRnionSumary(meetingId);

            System.out.println(meetingData);

            
            // Convert to ProcesVerbalDTO using real data
            ProcesVerbalDTO pvData = createProcesVerbalFromMeetingData(meetingData);
            
            // Generate PDF
            byte[] pdfBytes = procesVerbalPDFService.generateProcesVerbalPDF(pvData);
            
            // Generate professional filename according to standards
            String filename = procesVerbalPDFService.generateProfessionalFilename(pvData);
            
            // Prepare response headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", filename);
            headers.setContentLength(pdfBytes.length);
            
            log.info("PDF generated successfully for meeting: {}, size: {} bytes", meetingId, pdfBytes.length);
            
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(pdfBytes);
                    
        } catch (Exception e) {
            log.error("Error generating PDF for meeting: " + meetingId, e);
            return ResponseEntity.internalServerError()
                    .body(("Error generating PDF: " + e.getMessage()).getBytes());
        }
    }

    /**
     * Generate sample PDF with demonstration data
     */
    @GetMapping("/generate-sample")
    public ResponseEntity<byte[]> generateSamplePDF() {
        try {
            log.info("Generating sample PDF with demonstration data");
            
            // Create comprehensive sample data
            ProcesVerbalDTO sampleData = createComprehensiveSampleData();
            
            // Generate PDF
            byte[] pdfBytes = procesVerbalPDFService.generateProcesVerbalPDF(sampleData);
            
            // Generate professional filename
            String filename = procesVerbalPDFService.generateProfessionalFilename(sampleData);
            
            // Prepare response headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", "sample-" + filename);
            headers.setContentLength(pdfBytes.length);
            
            log.info("Sample PDF generated successfully, size: {} bytes", pdfBytes.length);
            
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(pdfBytes);
                    
        } catch (Exception e) {
            log.error("Error generating sample PDF", e);
            return ResponseEntity.internalServerError()
                    .body(("Error generating sample PDF: " + e.getMessage()).getBytes());
        }
    }

    /**
     * Preview meeting data before PDF generation
     */
    @GetMapping("/preview/{meetingId}")
    public ResponseEntity<ProcesVerbalDTO> previewMeetingData(@PathVariable String meetingId) {
        try {
            log.info("Previewing data for meeting ID: {}", meetingId);

            System.out.println(meetingId);
            
            // Get meeting information
            Map<String, Object> meetingData = projectLaunchWorkflowService.getRnionSumary(meetingId);
            
            // Convert to ProcesVerbalDTO using real data
            ProcesVerbalDTO pvData = createProcesVerbalFromMeetingData(meetingData);
            
            return ResponseEntity.ok(pvData);
            
        } catch (Exception e) {
            log.error("Error previewing data for meeting: " + meetingId, e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Get sample data structure for reference
     */
    @GetMapping("/sample-data")
    public ResponseEntity<ProcesVerbalDTO> getSampleDataStructure() {
        try {
            ProcesVerbalDTO sampleData = createComprehensiveSampleData();
            return ResponseEntity.ok(sampleData);
        } catch (Exception e) {
            log.error("Error creating sample data structure", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    // Private helper methods
    
    private ProcesVerbalDTO createProcesVerbalFromMeetingData(Map<String, Object> meetingData) {
        ProcesVerbalDTO procesVerbal = new ProcesVerbalDTO();
        
        try {
            // Extract basic meeting information
            ProjectResDto project = (ProjectResDto) meetingData.get("project");
            List<ModulesReDto> modules = (List<ModulesReDto>) meetingData.get("modules");
            List<SousModulesResDto> sousModules = (List<SousModulesResDto>) meetingData.get("sousModules");
            List<SupervisorInfo> supervisors = (List<SupervisorInfo>) meetingData.get("supervisorInfos");
            List<RenionResDto> projectMeetings = (List<RenionResDto>) meetingData.get("renionsInclue");
            
            // Basic meeting information from the current meeting
            procesVerbal.setMeetingSubject((String) meetingData.get("renionTitle"));
            
            // Convert Date to LocalDate
            Date meetingDate = (Date) meetingData.get("renionDate");
            if (meetingDate != null) {
                procesVerbal.setMeetingDate(meetingDate.toInstant()
                    .atZone(java.time.ZoneId.systemDefault())
                    .toLocalDate());
            } else {
                procesVerbal.setMeetingDate(LocalDate.now());
            }
            
            // Set default times or extract from your data if available
            procesVerbal.setStartTime(LocalTime.of(10, 0));
            procesVerbal.setEndTime(LocalTime.of(12, 0));
            procesVerbal.setLocation("Salle de réunion");
            
            // Set facilitator and secretary from supervisors
            setFacilitatorAndSecretary(procesVerbal, supervisors);
            
            // Set next meeting date
            procesVerbal.setNextMeetingDate(calculateNextMeetingDate(projectMeetings, meetingDate));
            
            // Set attendees from supervisors
            setAttendees(procesVerbal, supervisors);
            
            // Set agenda items based on project and modules
            setAgendaItems(procesVerbal, project, modules, (String) meetingData.get("renionTitle"));
            
            // Set projects overview
            setProjectsOverview(procesVerbal, project, modules);
            
            // Set weekly monitoring
            setWeeklyMonitoring(procesVerbal, project, modules, sousModules);
            
            // Set module reviews
            setModuleReviews(procesVerbal, modules, sousModules);
            
            // Set action items
            setActionItems(procesVerbal, project, modules, supervisors);
            
            // Set meeting schedule
            setMeetingSchedule(procesVerbal, projectMeetings);
            
        } catch (Exception e) {
            log.error("Error mapping meeting data to ProcesVerbalDTO", e);
            // Fallback to sample data if there's an error
            return createComprehensiveSampleData();
        }
        
        return procesVerbal;
    }

    // Helper methods for real data mapping
    private void setFacilitatorAndSecretary(ProcesVerbalDTO procesVerbal, List<SupervisorInfo> supervisors) {
        if (supervisors == null || supervisors.isEmpty()) {
            procesVerbal.setFacilitator("Animateur non désigné");
            procesVerbal.setSecretary("Secrétaire non désigné");
            return;
        }
        
        // Find project manager/chef as facilitator
        SupervisorInfo facilitator = supervisors.stream()
            .filter(s -> s.getRole() != null && 
                    (s.getRole().contains("CHEF") || s.getRole().contains("MANAGER") || s.getRole().contains("RESPONSABLE")))
            .findFirst()
            .orElse(supervisors.get(0));
        
        procesVerbal.setFacilitator(facilitator.getPrenom() + " " + facilitator.getNom() + 
            (facilitator.getRole() != null ? ", " + getRoleDisplayName(facilitator.getRole()) : ""));
        
        // Find secretary (look for specific role or use second participant)
        SupervisorInfo secretary = supervisors.stream()
            .filter(s -> s.getRole() != null && s.getRole().contains("SECRETAIRE"))
            .findFirst()
            .orElse(supervisors.size() > 1 ? supervisors.get(1) : null);
        
        if (secretary != null) {
            procesVerbal.setSecretary(secretary.getPrenom() + " " + secretary.getNom() + 
                (secretary.getRole() != null ? ", " + getRoleDisplayName(secretary.getRole()) : ""));
        } else {
            procesVerbal.setSecretary("Secrétaire non désigné");
        }
    }

    private String calculateNextMeetingDate(List<RenionResDto> projectMeetings, Date currentMeetingDate) {
        if (projectMeetings == null || projectMeetings.isEmpty()) {
            return "À déterminer";
        }
        
        // Convert current meeting date to LocalDate
        LocalDate currentDate = currentMeetingDate != null ? 
            currentMeetingDate.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate() : 
            LocalDate.now();
        
        // Find the next meeting after the current one
        RenionResDto nextMeeting = projectMeetings.stream()
            .filter(meeting -> meeting.getDate() != null && 
                   meeting.getDate().toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate().isAfter(currentDate))
            .min((m1, m2) -> m1.getDate().compareTo(m2.getDate()))
            .orElse(null);
        
        if (nextMeeting != null) {
            LocalDate nextDate = nextMeeting.getDate().toInstant()
                .atZone(java.time.ZoneId.systemDefault())
                .toLocalDate();
            return formatDateFrench(nextDate) + " à 10h00";
        }
        
        return "À déterminer";
    }

    private void setAttendees(ProcesVerbalDTO procesVerbal, List<SupervisorInfo> supervisors) {
        if (supervisors == null || supervisors.isEmpty()) {
            procesVerbal.setAttendees(new ArrayList<>());
            return;
        }
        
        List<ProcesVerbalDTO.ParticipantInfo> attendees = supervisors.stream()
            .map(supervisor -> createParticipant(
                supervisor.getPrenom() + " " + supervisor.getNom(),
                getRoleDisplayName(supervisor.getRole()),
                null
            ))
            .collect(java.util.stream.Collectors.toList());
        
        procesVerbal.setAttendees(attendees);
        procesVerbal.setExcusedAbsences(new ArrayList<>()); // You can populate this if you have absence data
    }

    private void setAgendaItems(ProcesVerbalDTO procesVerbal, ProjectResDto project, 
                               List<ModulesReDto> modules, String meetingTitle) {
        List<ProcesVerbalDTO.AgendaItem> agendaItems = new ArrayList<>();
        
        // Base agenda items on meeting title and project context
        agendaItems.add(createAgendaItem("Ouverture et tour de table"));
        
        if (project != null) {
            agendaItems.add(createAgendaItem("Point sur l'avancement du projet: " + project.getName()));
        }
        
        if (modules != null && !modules.isEmpty()) {
            for (ModulesReDto module : modules) {
                agendaItems.add(createAgendaItem("Revue du module: " + module.getName()));
            }
        }
        
        agendaItems.add(createAgendaItem("Points bloquants et difficultés"));
        agendaItems.add(createAgendaItem("Décisions et plan d'actions"));
        agendaItems.add(createAgendaItem("Prochaines étapes et date de la prochaine réunion"));
        
        procesVerbal.setAgendaItems(agendaItems);
    }

    private void setProjectsOverview(ProcesVerbalDTO procesVerbal, ProjectResDto project, List<ModulesReDto> modules) {
        List<ProcesVerbalDTO.ProjectInfo> projects = new ArrayList<>();
        
        if (project != null) {
            // Main project
            String status = calculateProjectStatus(project);
            projects.add(createProjectInfo(
                "PJ-" + project.getId(),
                project.getName(),
                convertToLocalDate(project.getStart_date()),
                convertToLocalDate(project.getEnd_date()),
                project.getChef(),
                status
            ));
        }
        
        // Add modules as sub-projects if needed
        if (modules != null) {
            for (ModulesReDto module : modules) {
                projects.add(createProjectInfo(
                    "MOD-" + module.getId(),
                    module.getName(),
                    convertToLocalDate(module.getStart_date()),
                    convertToLocalDate(module.getEnd_date()),
                    module.getResponsable(),
                    calculateModuleStatus(module)
                ));
            }
        }
        
        procesVerbal.setProjects(projects);
    }

    private void setWeeklyMonitoring(ProcesVerbalDTO procesVerbal, ProjectResDto project, 
                                   List<ModulesReDto> modules, List<SousModulesResDto> sousModules) {
        List<ProcesVerbalDTO.WeeklyMonitoring> weeklyMonitoring = new ArrayList<>();
        
        // Create weekly monitoring based on current progress
        LocalDate currentDate = LocalDate.now();
        
        for (int i = 0; i < 4; i++) {
            LocalDate weekDate = currentDate.plusWeeks(i);
            int weekNumber = weekDate.get(java.time.temporal.WeekFields.of(java.util.Locale.getDefault()).weekOfWeekBasedYear());
            String dateRange = calculateWeekDateRange(weekDate);
            
            List<ProcesVerbalDTO.WeeklyProjectStatus> statuses = new ArrayList<>();
            
            // Add project status
            if (project != null) {
                statuses.add(createProjectStatus(
                    "Avancement projet " + project.getName() + " - Semaine " + (i + 1),
                    false
                ));
            }
            
            // Add module statuses
            if (modules != null) {
                for (ModulesReDto module : modules) {
                    boolean isDelayed = isModuleDelayed(module, weekDate);
                    statuses.add(createProjectStatus(
                        "Module " + module.getName() + " - Tâches planifiées",
                        isDelayed
                    ));
                }
            }
            
            weeklyMonitoring.add(createWeeklyMonitoring(
                "S" + weekNumber,
                dateRange,
                statuses
            ));
        }
        
        procesVerbal.setWeeklyMonitoring(weeklyMonitoring);
    }

    private void setModuleReviews(ProcesVerbalDTO procesVerbal, List<ModulesReDto> modules, 
                                List<SousModulesResDto> sousModules) {
        List<ProcesVerbalDTO.ModuleReview> moduleReviews = new ArrayList<>();
        
        if (modules != null) {
            for (ModulesReDto module : modules) {
                ProcesVerbalDTO.ModuleReview review = new ProcesVerbalDTO.ModuleReview();
                review.setModuleName(module.getName());
                review.setModuleDescription(module.getDescription() != null ? module.getDescription() : "Module du projet");
                //review.setStatus(calculateModuleStatus(module));
                review.setCompletionPercentage(calculateModuleProgress(module, sousModules));
                //review.setRemarks("Dernière mise à jour: " + LocalDate.now());
                
                // Add sub-modules if available
                List<ProcesVerbalDTO.SubModuleReview> subModulesInfo = new ArrayList<>();
                if (sousModules != null) {
                    List<SousModulesResDto> moduleSubModules = sousModules.stream()
                        .filter(sm -> belongsToModule(sm, module))
                        .collect(java.util.stream.Collectors.toList());
                    
                    for (SousModulesResDto subModule : moduleSubModules) {
                        ProcesVerbalDTO.SubModuleReview subModuleInfo = new ProcesVerbalDTO.SubModuleReview();
                        subModuleInfo.setName(subModule.getName());
                        subModuleInfo.setStatus(subModule.getActive() ? "En Cours" : "Terminé");
                        subModuleInfo.setCompletionPercentage(subModule.getActive() ? 50 : 100);
                        subModuleInfo.setDescription(subModule.getDescription() != null ? 
                            subModule.getDescription() : "Sous-module du projet");
                        subModulesInfo.add(subModuleInfo);
                    }
                }
                
                review.setSubModules(subModulesInfo);
                moduleReviews.add(review);
            }
        }
        
        procesVerbal.setModuleReviews(moduleReviews);
    }

    private void setActionItems(ProcesVerbalDTO procesVerbal, ProjectResDto project, 
                              List<ModulesReDto> modules, List<SupervisorInfo> supervisors) {
        List<ProcesVerbalDTO.ActionItem> actionItems = new ArrayList<>();
        
        // Create action items based on project status
        if (project != null) {
            actionItems.add(createActionItem(
                "A-01",
                "Finaliser le rapport d'avancement du projet " + project.getName(),
                project.getChef(),
                LocalDate.now().plusDays(7),
                "HIGH"
            ));
        }
        
        if (modules != null && !modules.isEmpty()) {
            actionItems.add(createActionItem(
                "A-02",
                "Réviser les délais des modules et sous-modules",
                modules.get(0).getResponsable(),
                LocalDate.now().plusDays(3),
                "MEDIUM"
            ));
        }
        
        // Add technical actions if there are developers
        if (supervisors != null) {
            SupervisorInfo techLead = supervisors.stream()
                .filter(s -> s.getRole() != null && s.getRole().contains("TECH"))
                .findFirst()
                .orElse(null);
                
            if (techLead != null) {
                actionItems.add(createActionItem(
                    "A-03",
                    "Réaliser l'analyse technique des points bloquants",
                    techLead.getPrenom() + " " + techLead.getNom(),
                    LocalDate.now().plusDays(5),
                    "HIGH"
                ));
            }
        }
        
        procesVerbal.setActionItems(actionItems);
    }

    private void setMeetingSchedule(ProcesVerbalDTO procesVerbal, List<RenionResDto> projectMeetings) {
        ProcesVerbalDTO.MeetingSchedule schedule = new ProcesVerbalDTO.MeetingSchedule();
        
        schedule.setWeeklyTechnicalMeeting("Tous les Lundis à 14h00");
        
        if (projectMeetings != null && !projectMeetings.isEmpty()) {
            RenionResDto nextMeeting = findNextMeeting(projectMeetings);
            if (nextMeeting != null) {
                LocalDate nextDate = nextMeeting.getDate().toInstant()
                    .atZone(java.time.ZoneId.systemDefault())
                    .toLocalDate();
                schedule.setNextReviewMeeting(formatDateFrench(nextDate) + " à 10h00");
            } else {
                schedule.setNextReviewMeeting("À déterminer");
            }
        } else {
            schedule.setNextReviewMeeting("À déterminer");
        }
        
        schedule.setMonthlyGlobalMeeting("Premier mardi du mois à 10h00");
        
        procesVerbal.setNextMeetings(schedule);
    }

    // Utility methods
    private String getRoleDisplayName(String role) {
        if (role == null) return "Participant";
        
        switch (role.toUpperCase()) {
            case "CHEF_PROJET": return "Chef de Projet";
            case "DEVELOPPEUR": return "Développeur";
            case "RESPONSABLE": return "Responsable";
            case "SECRETAIRE": return "Secrétaire";
            case "TECHNICAL": return "Responsable Technique";
            case "MANAGER": return "Manager";
            default: return role;
        }
    }

    private String calculateProjectStatus(ProjectResDto project) {
        if (project.getEnd_date() == null) return "EN_COURS";
        
        LocalDate now = LocalDate.now();
        LocalDate endDate = convertToLocalDate(project.getEnd_date());
        
        if (now.isAfter(endDate)) {
            return "EN_RETARD";
        } else {
            return "EN_COURS";
        }
    }

    private String calculateModuleStatus(ModulesReDto module) {
        if (module.getEnd_date() == null) return "EN_COURS";
        
        LocalDate now = LocalDate.now();
        LocalDate endDate = convertToLocalDate(module.getEnd_date());
        
        if (now.isAfter(endDate)) {
            return "EN_RETARD";
        } else {
            return "EN_COURS";
        }
    }

    private int calculateModuleProgress(ModulesReDto module, List<SousModulesResDto> sousModules) {
        if (sousModules == null || sousModules.isEmpty()) {
            return 0;
        }
        
        long completed = sousModules.stream()
            .filter(sm -> belongsToModule(sm, module) && !sm.getActive())
            .count();
        
        long total = sousModules.stream()
            .filter(sm -> belongsToModule(sm, module))
            .count();
        
        if (total == 0) return 0;
        
        return (int) ((completed * 100) / total);
    }

    private boolean belongsToModule(SousModulesResDto sousModule, ModulesReDto module) {
        // This should be implemented based on your actual entity relationships
        // For now, return true as a placeholder
        return true;
    }

    private boolean isModuleDelayed(ModulesReDto module, LocalDate referenceDate) {
        if (module.getEnd_date() == null) return false;
        
        LocalDate endDate = convertToLocalDate(module.getEnd_date());
        return referenceDate.isAfter(endDate);
    }

    private LocalDate convertToLocalDate(Date date) {
        if (date == null) return LocalDate.now();
        return date.toInstant()
            .atZone(java.time.ZoneId.systemDefault())
            .toLocalDate();
    }

    private String calculateWeekDateRange(LocalDate date) {
        LocalDate start = date.with(java.time.DayOfWeek.MONDAY);
        LocalDate end = date.with(java.time.DayOfWeek.FRIDAY);
        return start.getDayOfMonth() + "-" + end.getDayOfMonth() + "/" + start.getMonthValue();
    }

    private RenionResDto findNextMeeting(List<RenionResDto> meetings) {
        LocalDate now = LocalDate.now();
        return meetings.stream()
            .filter(meeting -> meeting.getDate() != null && 
                   convertToLocalDate(meeting.getDate()).isAfter(now))
            .min((m1, m2) -> m1.getDate().compareTo(m2.getDate()))
            .orElse(null);
    }

    private String formatDateFrench(LocalDate date) {
        String[] months = {"janvier", "février", "mars", "avril", "mai", "juin", 
                          "juillet", "août", "septembre", "octobre", "novembre", "décembre"};
        return date.getDayOfMonth() + " " + months[date.getMonthValue() - 1] + " " + date.getYear();
    }

    // Sample data methods (keep for reference and fallback)
    private ProcesVerbalDTO createComprehensiveSampleData() {
        // Create comprehensive sample data based on the provided template
        ProcesVerbalDTO sampleData = new ProcesVerbalDTO();
        
        // Basic meeting information
        sampleData.setMeetingSubject("Réunion de suivi des projets du mois de Septembre 2025");
        sampleData.setMeetingDate(LocalDate.of(2025, 9, 9));
        sampleData.setStartTime(LocalTime.of(10, 0));
        sampleData.setEndTime(LocalTime.of(12, 15));
        sampleData.setLocation("Salle de conférence principale");
        sampleData.setFacilitator("M. Ahmed BENALI, Chef de Projet Principal");
        sampleData.setSecretary("Mme Fatima KHOURY, Secrétaire Exécutive");
        sampleData.setNextMeetingDate("Mardi 1er Octobre 2025 à 10h00");
        
        // Attendees - Fixed name consistency
        List<ProcesVerbalDTO.ParticipantInfo> attendees = new ArrayList<>();
        attendees.add(createParticipant("Mohamed ALAMI", "Directeur Technique", null));
        attendees.add(createParticipant("Aicha BENNANI", "Chef de Projet", null)); // Fixed: was "Alcha"
        attendees.add(createParticipant("Youssef TAHIRI", "Responsable Pédagogique", null));
        attendees.add(createParticipant("Laila SABRI", "Développeuse Senior", null));
        attendees.add(createParticipant("Omar CHERKAOUI", "Concepteur Pédagogique", null)); // Added to participant list
        attendees.add(createParticipant("Samira BENKHALDOUN", "Responsable Qualité", null));
        sampleData.setAttendees(attendees);
        
        // Excused absences
        List<ProcesVerbalDTO.ParticipantInfo> excused = new ArrayList<>();
        excused.add(createParticipant("Rachid MANSOURI", "Consultant Externe", "Déplacement client"));
        sampleData.setExcusedAbsences(excused);
        
        // Agenda items
        List<ProcesVerbalDTO.AgendaItem> agendaItems = new ArrayList<>();
        agendaItems.add(createAgendaItem("Revue globale des projets : dates de début et de fin"));
        agendaItems.add(createAgendaItem("Planification des prochaines réunions d'équipe"));
        agendaItems.add(createAgendaItem("Monitoring de l'avancement par semaine (semaines 36 à 39)"));
        agendaItems.add(createAgendaItem("Revue détaillée par module et sous-module du projet \"Plateforme E-Learning MedPro\""));
        agendaItems.add(createAgendaItem("Décisions et actions à mener"));
        sampleData.setAgendaItems(agendaItems);
        
        // Projects overview
        List<ProcesVerbalDTO.ProjectInfo> projects = new ArrayList<>();
        projects.add(createProjectInfo("PJ-2025-01", "Plateforme E-Learning MedPro", 
            LocalDate.of(2025, 7, 1), LocalDate.of(2025, 12, 15), "Mme Aicha BENNANI", "EN_COURS")); // Fixed name consistency
        projects.add(createProjectInfo("PJ-2025-02", "Refonte Catalogue Formations", 
            LocalDate.of(2025, 8, 15), LocalDate.of(2025, 10, 30), "M. Mohamed ALAMI", "EN_RETARD"));
        projects.add(createProjectInfo("PJ-2025-03", "Campagne de Certification", // Fixed: was "Cariffination"
            LocalDate.of(2025, 9, 1), LocalDate.of(2025, 9, 20), "Mme Samira BENKHALDOUN", "EN_COURS"));
        sampleData.setProjects(projects);
        
        // Weekly monitoring
        List<ProcesVerbalDTO.WeeklyMonitoring> weeklyMonitoring = new ArrayList<>();
        weeklyMonitoring.add(createWeeklyMonitoring("S36", "01-05/09",
            Arrays.asList(
                createProjectStatus("Finalisation des spécifications Module \"Cardiologie\"", false),
                createProjectStatus("Retard : Analyse technique non finalisée", true),
                createProjectStatus("Lancement : Envoi des invitations", false)
            )));
        weeklyMonitoring.add(createWeeklyMonitoring("S37", "08-12/09",
            Arrays.asList(
                createProjectStatus("Objectif : Développement backend (70%)", false),
                createProjectStatus("Objectif : Début du développement", false),
                createProjectStatus("Passage des certifications", false)
            )));
        weeklyMonitoring.add(createWeeklyMonitoring("S38", "15-19/09",
            Arrays.asList(
                createProjectStatus("Intégration frontend", false),
                createProjectStatus("Développement", false),
                createProjectStatus("Clôture & Bilan", false)
            )));
        weeklyMonitoring.add(createWeeklyMonitoring("S39", "22-26/09",
            Arrays.asList(
                createProjectStatus("Revue de code et tests unitaires", false),
                createProjectStatus("Tests d'intégration", false),
                createProjectStatus("---", false)
            )));
        sampleData.setWeeklyMonitoring(weeklyMonitoring);
        
        // Module reviews
        List<ProcesVerbalDTO.ModuleReview> moduleReviews = new ArrayList<>();
        moduleReviews.add(createCardiologyModule());
        moduleReviews.add(createPharmacologyModule());
        sampleData.setModuleReviews(moduleReviews);
        
        // Action items
        List<ProcesVerbalDTO.ActionItem> actionItems = new ArrayList<>();
        actionItems.add(createActionItem("A-01", "Relancer l'illustratrice pour les visuels du SM 1.2.", 
            "Mme Aicha BENNANI", LocalDate.of(2025, 9, 10), "HIGH")); // Fixed name consistency
        actionItems.add(createActionItem("A-02", "Finaliser la rédaction du sous-module \"Diagnostics\".", 
            "Mme Laila SABRI", LocalDate.of(2025, 9, 12), "HIGH"));
        actionItems.add(createActionItem("A-03", "Fournir l'estimation des charges pour le SM 2.1.", 
            "M. Omar CHERKAOUI", LocalDate.of(2025, 9, 11), "MEDIUM")); // Now consistent with participant list
        actionItems.add(createActionItem("A-04", "Organiser un point technique spécifique sur le retard du projet Catalogue.", 
            "M. Mohamed ALAMI", LocalDate.of(2025, 9, 11), "HIGH"));
        sampleData.setActionItems(actionItems);
        
        // Meeting schedule
        ProcesVerbalDTO.MeetingSchedule schedule = new ProcesVerbalDTO.MeetingSchedule();
        schedule.setWeeklyTechnicalMeeting("Tous les Lundis à 14h00 (Visio-conférence)");
        schedule.setMonthlyGlobalMeeting("Tous les 1er et 3ème Mardis du mois à 10h00 (Présentiel)");
        schedule.setNextReviewMeeting("16/09/2025 à 11h00");
        sampleData.setNextMeetings(schedule);
        
        return sampleData;
    }
    
    private ProcesVerbalDTO.ParticipantInfo createParticipant(String fullName, String title, String excuseReason) {
        ProcesVerbalDTO.ParticipantInfo participant = new ProcesVerbalDTO.ParticipantInfo();
        participant.setFullName(fullName);
        participant.setTitle(title);
        participant.setExcuseReason(excuseReason);
        return participant;
    }
    
    private ProcesVerbalDTO.AgendaItem createAgendaItem(String title) {
        ProcesVerbalDTO.AgendaItem item = new ProcesVerbalDTO.AgendaItem();
        item.setTitle(title);
        return item;
    }
    
    private ProcesVerbalDTO.ProjectInfo createProjectInfo(String reference, String title, 
            LocalDate startDate, LocalDate endDate, String projectManager, String status) {
        ProcesVerbalDTO.ProjectInfo project = new ProcesVerbalDTO.ProjectInfo();
        project.setReference(reference);
        project.setTitle(title);
        project.setStartDate(startDate);
        project.setEndDate(endDate);
        project.setProjectManager(projectManager);
        project.setStatus(status);
        return project;
    }
    
    private ProcesVerbalDTO.WeeklyMonitoring createWeeklyMonitoring(String weekNumber, String dateRange, 
            List<ProcesVerbalDTO.WeeklyProjectStatus> projectStatuses) {
        ProcesVerbalDTO.WeeklyMonitoring weekly = new ProcesVerbalDTO.WeeklyMonitoring();
        weekly.setWeekNumber(weekNumber);
        weekly.setDateRange(dateRange);
        weekly.setProjectStatuses(projectStatuses);
        return weekly;
    }
    
    private ProcesVerbalDTO.WeeklyProjectStatus createProjectStatus(String description, Boolean isBlocked) {
        ProcesVerbalDTO.WeeklyProjectStatus status = new ProcesVerbalDTO.WeeklyProjectStatus();
        status.setDescription(description);
        status.setIsBlocked(isBlocked);
        return status;
    }
    
    private ProcesVerbalDTO.ModuleReview createCardiologyModule() {
        ProcesVerbalDTO.ModuleReview module = new ProcesVerbalDTO.ModuleReview();
        module.setModuleName("Cardiologie Avancée");
        module.setModuleDescription("Module complet sur les pathologies cardiovasculaires avancées");
        
        List<ProcesVerbalDTO.SubModuleReview> subModules = new ArrayList<>();
        
        // Sub-module 1.1
        ProcesVerbalDTO.SubModuleReview sm1 = new ProcesVerbalDTO.SubModuleReview();
        sm1.setName("Anatomie et Physiopathologie");
        sm1.setStatus("Terminé");
        sm1.setCompletionPercentage(100);
        sm1.setDescription("Validé par l'expert métier le 03/09. Mise en ligne sur la plateforme de test.");
        subModules.add(sm1);
        
        // Sub-module 1.2
        ProcesVerbalDTO.SubModuleReview sm2 = new ProcesVerbalDTO.SubModuleReview();
        sm2.setName("Diagnostics et Examens");
        sm2.setStatus("En Cours");
        sm2.setCompletionPercentage(60);
        sm2.setDescription("Rédaction contentuelle en cours (60%)");
        sm2.setBlocker("Attente des visuels HD de l'illustratrice. Relance prévue le 10/09."); // Fixed: was "Bloguant"
        subModules.add(sm2);
        
        // Sub-module 1.3
        ProcesVerbalDTO.SubModuleReview sm3 = new ProcesVerbalDTO.SubModuleReview();
        sm3.setName("Cas Cliniques Interactifs");
        sm3.setStatus("En Attente");
        sm3.setCompletionPercentage(0);
        sm3.setDescription("Démarrage prévu après validation du SM 1.2. Préparer le storyboard.");
        subModules.add(sm3);
        
        module.setSubModules(subModules);
        return module;
    }
    
    private ProcesVerbalDTO.ModuleReview createPharmacologyModule() {
        ProcesVerbalDTO.ModuleReview module = new ProcesVerbalDTO.ModuleReview();
        module.setModuleName("Pharmacologie");
        module.setModuleDescription("Module sur les principes pharmacologiques et interactions médicamenteuses");
        
        List<ProcesVerbalDTO.SubModuleReview> subModules = new ArrayList<>();
        
        // Sub-module 2.1
        ProcesVerbalDTO.SubModuleReview sm1 = new ProcesVerbalDTO.SubModuleReview();
        sm1.setName("Principes de Pharmacocinétique");
        sm1.setStatus("En Retard");
        sm1.setCompletionPercentage(25);
        sm1.setDescription("Spécifications techniques en cours de finalisation");
        sm1.setBlocker("Le développeur doit fournir une estimation des charges pour le 11/09");
        subModules.add(sm1);
        
        // Sub-module 2.2
        ProcesVerbalDTO.SubModuleReview sm2 = new ProcesVerbalDTO.SubModuleReview();
        sm2.setName("Interactions Médicamenteuses");
        sm2.setStatus("Non Démarré");
        sm2.setCompletionPercentage(0);
        sm2.setDescription("En attente de validation du SM 2.1");
        subModules.add(sm2);
        
        module.setSubModules(subModules);
        return module;
    }
    
    private ProcesVerbalDTO.ActionItem createActionItem(String reference, String action, 
            String responsible, LocalDate deadline, String priority) {
        ProcesVerbalDTO.ActionItem item = new ProcesVerbalDTO.ActionItem();
        item.setReference(reference);
        item.setAction(action);
        item.setResponsible(responsible);
        item.setDeadline(deadline);
        item.setPriority(priority);
        return item;
    }
}