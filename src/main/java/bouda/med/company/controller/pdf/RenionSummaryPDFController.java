package bouda.med.company.controller.pdf;

import bouda.med.company.DTO.projet.ProjectResDto;
import bouda.med.company.services.pdf.RenionSummaryPDFService;
import bouda.med.company.services.workflow.ProjectLaunchWorkflowService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Controller for generating meeting summary PDF reports
 */
@RestController
@RequestMapping("/api/v1/pdf/renion-summary")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "PDF Reports", description = "Endpoints for generating PDF reports")
@SecurityRequirement(name = "bearerAuth")
public class RenionSummaryPDFController {

    private final RenionSummaryPDFService renionSummaryPDFService;
    private final ProjectLaunchWorkflowService projectLaunchWorkflowService;

    /**
     * Generate comprehensive meeting summary PDF report
     */
    @GetMapping("/generate/{renionId}")
    @Operation(
        summary = "Générer un rapport PDF de résumé de réunion",
        description = "Génère un rapport PDF complet incluant les détails du projet, modules, sous-modules et réunions"
    )
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<byte[]> generateMeetingSummaryPDF(
            @Parameter(description = "ID de la réunion", required = true)
            @PathVariable String renionId) {
        
        try {
            log.info("Generating meeting summary PDF for renion ID: {}", renionId);
            
            // Get meeting summary data first to extract project info for filename
            Map<String, Object> summaryData = projectLaunchWorkflowService.getRnionSumary(renionId);
            ProjectResDto project = (ProjectResDto) summaryData.get("project");
            
            // Generate PDF
            byte[] pdfContent = renionSummaryPDFService.generateRenionSummaryPDF(renionId);
            
            // Generate filename
            String filename = renionSummaryPDFService.generateFilename(renionId, project);
            
            log.info("Successfully generated meeting summary PDF for renion ID: {}, size: {} bytes", 
                     renionId, pdfContent.length);
            
            // Set response headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", filename);
            headers.setContentLength(pdfContent.length);
            
            return new ResponseEntity<>(pdfContent, headers, HttpStatus.OK);
            
        } catch (Exception e) {
            log.error("Error generating meeting summary PDF for renion ID: {}", renionId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(("Erreur lors de la génération du PDF: " + e.getMessage()).getBytes());
        }
    }

    /**
     * Preview meeting summary data (without generating PDF)
     */
    @GetMapping("/preview/{renionId}")
    @Operation(
        summary = "Prévisualiser les données du résumé de réunion",
        description = "Retourne les données qui seront utilisées pour générer le PDF sans générer le fichier"
    )
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> previewMeetingSummaryData(
            @Parameter(description = "ID de la réunion", required = true)
            @PathVariable String renionId) {
        
        try {
            log.info("Previewing meeting summary data for renion ID: {}", renionId);
            
            Map<String, Object> summaryData = projectLaunchWorkflowService.getRnionSumary(renionId);
            
            log.info("Successfully retrieved meeting summary data for renion ID: {}", renionId);
            
            return ResponseEntity.ok(summaryData);
            
        } catch (Exception e) {
            log.error("Error retrieving meeting summary data for renion ID: {}", renionId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Erreur lors de la récupération des données: " + e.getMessage()));
        }
    }

    /**
     * Health check endpoint for PDF service
     */
    @GetMapping("/health")
    @Operation(
        summary = "Vérification de l'état du service PDF",
        description = "Vérifie si le service de génération PDF est opérationnel"
    )
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> healthCheck() {
        try {
            return ResponseEntity.ok(Map.of(
                "status", "OK",
                "service", "RenionSummaryPDFService",
                "timestamp", java.time.LocalDateTime.now().toString(),
                "message", "Service PDF opérationnel"
            ));
        } catch (Exception e) {
            log.error("PDF service health check failed", e);
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of(
                        "status", "ERROR",
                        "service", "RenionSummaryPDFService",
                        "timestamp", java.time.LocalDateTime.now().toString(),
                        "error", e.getMessage()
                    ));
        }
    }
}