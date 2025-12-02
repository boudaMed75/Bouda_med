package bouda.med.company.controller.Admin;

import bouda.med.company.DTO.exam.ConstructionExamDTO;
import bouda.med.company.services.pdf.ConstructionExamPDFService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Controller for generating construction exam PDFs
 * Handles different types of building construction exams with professional formatting
 */
@RestController
@RequestMapping("/api/v1/admin/construction-exams")
@RequiredArgsConstructor
@Slf4j
@PreAuthorize("hasRole('ADMIN')")
@CrossOrigin(origins = "*")
public class ConstructionExamController {

    private final ConstructionExamPDFService constructionExamPDFService;

    /**
     * Generate PDF for a custom construction exam
     */
    @PostMapping("/generate-pdf")
    public ResponseEntity<byte[]> generateConstructionExamPDF(@RequestBody ConstructionExamDTO examData) {
        try {
            log.info("Generating construction exam PDF: {}", examData.getExamTitle());
            
            // Generate PDF
            byte[] pdfBytes = constructionExamPDFService.generateConstructionExamPDF(examData);
            
            // Generate professional filename
            String filename = constructionExamPDFService.generateExamFilename(examData);
            
            // Prepare response headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", filename);
            headers.setContentLength(pdfBytes.length);
            
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(pdfBytes);
                    
        } catch (Exception e) {
            log.error("Error generating construction exam PDF", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Generate a sample BAC PRO construction exam similar to the provided document
     */
    @GetMapping("/generate-sample-bac-pro")
    public ResponseEntity<byte[]> generateSampleBacProExam() {
        try {
            log.info("Generating sample BAC PRO construction exam");
            
            ConstructionExamDTO examData = createSampleBacProExam();
            
            // Generate PDF
            byte[] pdfBytes = constructionExamPDFService.generateConstructionExamPDF(examData);
            
            // Generate professional filename
            String filename = constructionExamPDFService.generateExamFilename(examData);
            
            // Prepare response headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", filename);
            headers.setContentLength(pdfBytes.length);
            
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(pdfBytes);
                    
        } catch (Exception e) {
            log.error("Error generating sample BAC PRO exam PDF", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Generate a CAP construction exam
     */
    @GetMapping("/generate-sample-cap")
    public ResponseEntity<byte[]> generateSampleCapExam() {
        try {
            log.info("Generating sample CAP construction exam");
            
            ConstructionExamDTO examData = createSampleCapExam();
            
            // Generate PDF
            byte[] pdfBytes = constructionExamPDFService.generateConstructionExamPDF(examData);
            
            // Generate professional filename
            String filename = constructionExamPDFService.generateExamFilename(examData);
            
            // Prepare response headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", filename);
            headers.setContentLength(pdfBytes.length);
            
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(pdfBytes);
                    
        } catch (Exception e) {
            log.error("Error generating sample CAP exam PDF", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Create sample BAC PRO exam data based on the provided document structure
     */
    private ConstructionExamDTO createSampleBacProExam() {
        return ConstructionExamDTO.builder()
                .examId("EXAM-BACPRO-2025-001")
                .examTitle("ÉPREUVE DE SYNTHÈSE - GROS ŒUVRES DU BÂTIMENT")
                .examType("EPREUVE_DE_SYNTHESE")
                .specialty("GROS_OEUVRES_BATIMENT")
                .level("BAC_PRO")
                .academicYear("2024-2025")
                .examDate(LocalDate.of(2025, 6, 15))
                .startTime(LocalTime.of(8, 0))
                .endTime(LocalTime.of(12, 0))
                .duration(240) // 4 hours
                .location("Centre d'examen - Salle A")
                .institutionName("ACADÉMIE RÉGIONALE D'ÉDUCATION ET DE FORMATION")
                .institutionAddress("Avenue Mohammed V, Casablanca")
                .institutionPhone("+212 522 XX XX XX")
                .institutionEmail("examens@aref.ma")
                .instructions(createBacProInstructions())
                .sections(createBacProSections())
                .technicalDocuments(createTechnicalDocuments())
                .references(createReferences())
                .gradingInfo(createGradingInfo())
                .build();
    }

    /**
     * Create sample CAP exam data
     */
    private ConstructionExamDTO createSampleCapExam() {
        return ConstructionExamDTO.builder()
                .examId("EXAM-CAP-2025-001")
                .examTitle("EXAMEN CAP - MAÇONNERIE")
                .examType("EXAMEN_FINAL")
                .specialty("MACONNERIE")
                .level("CAP")
                .academicYear("2024-2025")
                .examDate(LocalDate.of(2025, 6, 10))
                .startTime(LocalTime.of(9, 0))
                .endTime(LocalTime.of(11, 30))
                .duration(150) // 2.5 hours
                .location("Centre de formation professionnelle")
                .institutionName("INSTITUT DE FORMATION PROFESSIONNELLE")
                .instructions(createCapInstructions())
                .sections(createCapSections())
                .gradingInfo(createCapGradingInfo())
                .build();
    }

    private ConstructionExamDTO.ExamInstructions createBacProInstructions() {
        return ConstructionExamDTO.ExamInstructions.builder()
                .generalInstructions("Cet examen évalue vos compétences en gros œuvres du bâtiment. Lisez attentivement toutes les questions avant de commencer. Gérez votre temps efficacement.")
                .specificInstructions(Arrays.asList(
                    "Répondez à toutes les questions dans l'ordre",
                    "Justifiez vos réponses par des calculs détaillés",
                    "Utilisez les documents techniques fournis",
                    "Respectez les normes de construction en vigueur"
                ))
                .materialsList(Arrays.asList(
                    "Calculatrice scientifique",
                    "Règle graduée et équerre",
                    "Stylos et crayons",
                    "Documents techniques fournis"
                ))
                .timeManagementAdvice("Section 1: 60 min, Section 2: 90 min, Section 3: 90 min")
                .calculatorAllowed(true)
                .documentsAllowed(true)
                .submissionInstructions("Remettez toutes les feuilles avec votre nom et numéro de candidat")
                .build();
    }

    private ConstructionExamDTO.ExamInstructions createCapInstructions() {
        return ConstructionExamDTO.ExamInstructions.builder()
                .generalInstructions("Examen pratique et théorique de maçonnerie. Démontrez vos compétences techniques et théoriques.")
                .specificInstructions(Arrays.asList(
                    "Partie théorique: 1h30",
                    "Partie pratique: 1h",
                    "Respectez les consignes de sécurité"
                ))
                .materialsList(Arrays.asList(
                    "Calculatrice simple",
                    "Matériel de tracé",
                    "Équipements de protection individuelle"
                ))
                .calculatorAllowed(true)
                .documentsAllowed(false)
                .build();
    }

    private List<ConstructionExamDTO.ExamSection> createBacProSections() {
        List<ConstructionExamDTO.ExamSection> sections = new ArrayList<>();

        // Section 1: Connaissances théoriques
        sections.add(ConstructionExamDTO.ExamSection.builder()
                .sectionNumber(1)
                .sectionTitle("CONNAISSANCES THÉORIQUES")
                .sectionDescription("Cette section évalue vos connaissances fondamentales en construction.")
                .totalPoints(60)
                .estimatedDuration(60)
                .difficulty("MOYEN")
                .questions(createTheoreticalQuestions())
                .build());

        // Section 2: Calculs et dimensionnement
        sections.add(ConstructionExamDTO.ExamSection.builder()
                .sectionNumber(2)
                .sectionTitle("CALCULS ET DIMENSIONNEMENT")
                .sectionDescription("Calculs de structure et dimensionnement d'éléments.")
                .totalPoints(80)
                .estimatedDuration(90)
                .difficulty("DIFFICILE")
                .questions(createCalculationQuestions())
                .build());

        // Section 3: Analyse de plans
        sections.add(ConstructionExamDTO.ExamSection.builder()
                .sectionNumber(3)
                .sectionTitle("ANALYSE DE PLANS ET MISE EN ŒUVRE")
                .sectionDescription("Lecture de plans et procédures de mise en œuvre.")
                .totalPoints(60)
                .estimatedDuration(90)
                .difficulty("MOYEN")
                .questions(createPlanAnalysisQuestions())
                .build());

        return sections;
    }

    private List<ConstructionExamDTO.ExamSection> createCapSections() {
        List<ConstructionExamDTO.ExamSection> sections = new ArrayList<>();

        sections.add(ConstructionExamDTO.ExamSection.builder()
                .sectionNumber(1)
                .sectionTitle("TECHNOLOGIE ET MATÉRIAUX")
                .sectionDescription("Connaissances de base en maçonnerie.")
                .totalPoints(40)
                .estimatedDuration(45)
                .difficulty("FACILE")
                .questions(createCapTheoreticalQuestions())
                .build());

        sections.add(ConstructionExamDTO.ExamSection.builder()
                .sectionNumber(2)
                .sectionTitle("MISE EN ŒUVRE PRATIQUE")
                .sectionDescription("Application pratique des techniques de maçonnerie.")
                .totalPoints(60)
                .estimatedDuration(105)
                .difficulty("MOYEN")
                .questions(createCapPracticalQuestions())
                .build());

        return sections;
    }

    private List<ConstructionExamDTO.Question> createTheoreticalQuestions() {
        List<ConstructionExamDTO.Question> questions = new ArrayList<>();

        questions.add(ConstructionExamDTO.Question.builder()
                .questionId("Q1")
                .questionNumber(1)
                .questionType("MULTIPLE_CHOICE")
                .questionText("Quelle est la résistance caractéristique minimale du béton pour les fondations ?")
                .points(4)
                .choices(Arrays.asList(
                    ConstructionExamDTO.Choice.builder().choiceId("A").choiceText("C20/25").isCorrect(false).build(),
                    ConstructionExamDTO.Choice.builder().choiceId("B").choiceText("C25/30").isCorrect(true).build(),
                    ConstructionExamDTO.Choice.builder().choiceId("C").choiceText("C30/37").isCorrect(false).build(),
                    ConstructionExamDTO.Choice.builder().choiceId("D").choiceText("C35/45").isCorrect(false).build()
                ))
                .build());

        questions.add(ConstructionExamDTO.Question.builder()
                .questionId("Q2")
                .questionNumber(2)
                .questionType("SHORT_ANSWER")
                .questionText("Citez trois avantages de l'utilisation du béton armé dans la construction.")
                .points(6)
                .expectedAnswerType("Liste de 3 avantages avec explications brèves")
                .build());

        return questions;
    }

    private List<ConstructionExamDTO.Question> createCalculationQuestions() {
        List<ConstructionExamDTO.Question> questions = new ArrayList<>();

        questions.add(ConstructionExamDTO.Question.builder()
                .questionId("Q3")
                .questionNumber(3)
                .questionType("CALCULATION")
                .questionText("Calculez la section d'acier nécessaire pour une poutre en béton armé de portée 6m, soumise à une charge uniformément répartie de 15 kN/m.")
                .context("Données: fc28 = 25 MPa, fe = 500 MPa, fissuration peu préjudiciable")
                .points(15)
                .expectedAnswerType("Calcul détaillé avec résultat en cm²")
                .hint("Utilisez la méthode des états limites")
                .build());

        return questions;
    }

    private List<ConstructionExamDTO.Question> createPlanAnalysisQuestions() {
        List<ConstructionExamDTO.Question> questions = new ArrayList<>();

        questions.add(ConstructionExamDTO.Question.builder()
                .questionId("Q4")
                .questionNumber(4)
                .questionType("LONG_ANSWER")
                .questionText("Analysez le plan de fondation ci-joint et décrivez la séquence de mise en œuvre des fondations.")
                .context("Se référer au plan de fondation P-01 en annexe")
                .points(20)
                .expectedAnswerType("Description détaillée de la séquence en 8-10 étapes")
                .build());

        return questions;
    }

    private List<ConstructionExamDTO.Question> createCapTheoreticalQuestions() {
        List<ConstructionExamDTO.Question> questions = new ArrayList<>();

        questions.add(ConstructionExamDTO.Question.builder()
                .questionId("CAP-Q1")
                .questionNumber(1)
                .questionType("TRUE_FALSE")
                .questionText("Le mortier de chaux est plus résistant que le mortier de ciment.")
                .points(2)
                .build());

        return questions;
    }

    private List<ConstructionExamDTO.Question> createCapPracticalQuestions() {
        List<ConstructionExamDTO.Question> questions = new ArrayList<>();

        questions.add(ConstructionExamDTO.Question.builder()
                .questionId("CAP-Q2")
                .questionNumber(2)
                .questionType("LONG_ANSWER")
                .questionText("Décrivez la procédure de montage d'un mur en parpaings de 20 cm.")
                .points(15)
                .expectedAnswerType("Description étape par étape avec outils et matériaux")
                .build());

        return questions;
    }

    private List<ConstructionExamDTO.TechnicalDocument> createTechnicalDocuments() {
        List<ConstructionExamDTO.TechnicalDocument> documents = new ArrayList<>();

        documents.add(ConstructionExamDTO.TechnicalDocument.builder()
                .documentId("PLAN-001")
                .documentTitle("Plan de fondation - Échelle 1/100")
                .documentType("PLAN")
                .description("Plan de fondation avec détails des semelles et longrines")
                .usage("À utiliser pour la section 3, questions 4 et 5")
                .build());

        documents.add(ConstructionExamDTO.TechnicalDocument.builder()
                .documentId("SPEC-001")
                .documentTitle("Spécifications techniques béton")
                .documentType("SPECIFICATION")
                .description("Tableau des classes de résistance et dosages")
                .usage("Référence pour tous les calculs de béton")
                .build());

        return documents;
    }

    private List<ConstructionExamDTO.Reference> createReferences() {
        List<ConstructionExamDTO.Reference> references = new ArrayList<>();

        references.add(ConstructionExamDTO.Reference.builder()
                .referenceType("NORME")
                .title("Eurocode 2 - Calcul des structures en béton")
                .reference("NF EN 1992-1-1")
                .description("Norme européenne pour le calcul des structures en béton armé")
                .build());

        references.add(ConstructionExamDTO.Reference.builder()
                .referenceType("LIVRE")
                .title("Précis de Bâtiment")
                .author("A. Capliez")
                .publication("Éditions Nathan Technique")
                .description("Manuel de référence pour les techniques de construction")
                .build());

        return references;
    }

    private ConstructionExamDTO.GradingInfo createGradingInfo() {
        return ConstructionExamDTO.GradingInfo.builder()
                .totalPoints(200)
                .gradingScale(ConstructionExamDTO.GradingScale.builder()
                    .excellentThreshold(16.0)
                    .goodThreshold(14.0)
                    .satisfactoryThreshold(12.0)
                    .passThreshold(10.0)
                    .maxScore(20.0)
                    .build())
                .gradingInstructions("Barème sur 200 points, note finale sur 20")
                .hasBonus(false)
                .build();
    }

    private ConstructionExamDTO.GradingInfo createCapGradingInfo() {
        return ConstructionExamDTO.GradingInfo.builder()
                .totalPoints(100)
                .gradingScale(ConstructionExamDTO.GradingScale.builder()
                    .passThreshold(10.0)
                    .maxScore(20.0)
                    .build())
                .gradingInstructions("Barème sur 100 points, note finale sur 20")
                .hasBonus(false)
                .build();
    }
}