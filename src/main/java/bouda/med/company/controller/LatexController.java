package bouda.med.company.controller;

import bouda.med.company.services.latex.LatexCompilerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/latex")
@CrossOrigin("*") // Enabling CORS for development
public class LatexController {

    private final LatexCompilerService latexCompilerService;

    @Autowired
    public LatexController(LatexCompilerService latexCompilerService) {
        this.latexCompilerService = latexCompilerService;
    }

    /**
     * Endpoint to compile LaTeX code to PDF.
     * Expects a raw LaTeX string in the body.
     */
    @PostMapping("/compile")
    public ResponseEntity<?> compile(@RequestBody String latexContent) {
        try {
            if (latexContent == null || latexContent.trim().isEmpty()) {
                return ResponseEntity.badRequest().body("LaTeX content is empty.");
            }

            // Minimal LaTeX structure check could be added here if needed

            byte[] pdfBytes = latexCompilerService.compileToPdf(latexContent);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=document.pdf")
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(pdfBytes);

        } catch (Exception e) {
            e.printStackTrace(); // Log error for debugging
            return ResponseEntity.internalServerError().body("Compilation error: " + e.getMessage());
        }
    }
}
