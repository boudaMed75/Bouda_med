package bouda.med.company.DTO.exam;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * DTO for Building Construction Exam PDF generation
 * Based on the BAC PRO EPREUVE DE SYNTHESE - GROS OEUVRES du BATIMENT structure
 */
@Data
@Builder(toBuilder = true)  // Add toBuilder = true parameter
@NoArgsConstructor
@AllArgsConstructor
public class ConstructionExamDTO {
    
    // Exam Metadata
    private String examId;
    private String examTitle;
    private String examType; // "EPREUVE_DE_SYNTHESE", "EVALUATION_CONTINUE", "EXAMEN_FINAL"
    private String specialty; // "GROS_OEUVRES_BATIMENT", "SECOND_OEUVRE", "ELECTRICITE", etc.
    private String level; // "BAC_PRO", "CAP", "BTS", "LICENCE"
    private String academicYear;
    private LocalDate examDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private Integer duration; // Duration in minutes
    private String location;
    
    // Institution Information
    private String institutionName;
    private String institutionAddress;
    private String institutionPhone;
    private String institutionEmail;
    private String logoPath;
    
    // Exam Instructions
    private ExamInstructions instructions;
    
    // Exam Content
    private List<ExamSection> sections;
    private List<TechnicalDocument> technicalDocuments;
    private List<Reference> references;
    
    // Grading Information
    private GradingInfo gradingInfo;
    
    // Answer Sheet Configuration
    private AnswerSheetConfig answerSheetConfig;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ExamInstructions {
        private String generalInstructions;
        private List<String> specificInstructions;
        private List<String> materialsList; // Materials and tools allowed
        private String timeManagementAdvice;
        private String gradingCriteria;
        private Boolean calculatorAllowed;
        private Boolean documentsAllowed;
        private String submissionInstructions;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ExamSection {
        private Integer sectionNumber;
        private String sectionTitle;
        private String sectionDescription;
        private Integer totalPoints;
        private Integer estimatedDuration; // in minutes
        private String difficulty; // "FACILE", "MOYEN", "DIFFICILE"
        private List<Question> questions;
        private List<PracticalExercise> practicalExercises;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Question {
        private String questionId;
        private Integer questionNumber;
        private String questionType; // "MULTIPLE_CHOICE", "TRUE_FALSE", "SHORT_ANSWER", "LONG_ANSWER", "CALCULATION"
        private String questionText;
        private String context; // Additional context or scenario
        private List<String> figures; // Paths to images/diagrams
        private List<Choice> choices; // For multiple choice questions
        private Integer points;
        private String expectedAnswerType;
        private String hint; // Optional hint for students
        private List<String> keywords; // Keywords for grading
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Choice {
        private String choiceId;
        private String choiceText;
        private Boolean isCorrect;
        private String explanation; // Explanation for the choice
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PracticalExercise {
        private String exerciseId;
        private Integer exerciseNumber;
        private String exerciseTitle;
        private String description;
        private String scenario;
        private List<String> technicalDrawings; // Paths to technical drawings
        private List<String> specifications;
        private List<Task> tasks;
        private Integer totalPoints;
        private String evaluationCriteria;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Task {
        private Integer taskNumber;
        private String taskDescription;
        private String expectedOutput;
        private Integer points;
        private String difficulty;
        private List<String> resources; // Resources needed for this task
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TechnicalDocument {
        private String documentId;
        private String documentTitle;
        private String documentType; // "PLAN", "SCHEMA", "TABLEAU", "NORME", "SPECIFICATION"
        private String description;
        private String filePath;
        private Boolean isReference; // Is this a reference document or part of the exam
        private String usage; // How this document should be used in the exam
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Reference {
        private String referenceType; // "NORME", "LIVRE", "DOCUMENT_TECHNIQUE", "SITE_WEB"
        private String title;
        private String author;
        private String publication;
        private String reference; // Reference number or ISBN
        private String description;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GradingInfo {
        private Integer totalPoints;
        private GradingScale gradingScale;
        private List<CompetencyEvaluation> competencies;
        private String gradingInstructions;
        private Boolean hasBonus;
        private Integer bonusPoints;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GradingScale {
        private Double excellentThreshold; // e.g., 16.0/20
        private Double goodThreshold; // e.g., 14.0/20
        private Double satisfactoryThreshold; // e.g., 12.0/20
        private Double passThreshold; // e.g., 10.0/20
        private Double maxScore; // e.g., 20.0
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CompetencyEvaluation {
        private String competencyCode;
        private String competencyTitle;
        private String competencyDescription;
        private Integer maxPoints;
        private List<String> evaluationCriteria;
        private String skillLevel; // "DEBUTANT", "INTERMEDIAIRE", "AVANCE", "EXPERT"
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AnswerSheetConfig {
        private Boolean separateAnswerSheet;
        private String answerSheetType; // "BUBBLE_SHEET", "FREE_FORM", "STRUCTURED"
        private Integer answersPerPage;
        private Boolean includeStudentInfo;
        private List<String> studentInfoFields; // "NOM", "PRENOM", "NUMERO_ETUDIANT", etc.
        private Boolean includeSignature;
    }
}