package bouda.med.company.services.pdf;

import bouda.med.company.DTO.exam.ConstructionExamDTO;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.FileInputStream;
import java.time.format.DateTimeFormatter;
import java.time.LocalDate;
import java.util.List;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * Service for generating professional PDF construction exams
 * Specialized for building construction exams with technical drawings and professional formatting
 */
@Service
@Slf4j
public class ConstructionExamPDFService {

    // Institution Information
    private static final String DEFAULT_INSTITUTION = "INSTITUT DE FORMATION PROFESSIONNELLE";
    private static final String DEFAULT_ADDRESS = "123 Avenue de la Formation, Casablanca 20000, Maroc";
    private static final String DEFAULT_PHONE = "+212 5 22 XX XX XX";
    private static final String DEFAULT_EMAIL = "examens@ifp.ma";
    
    // Colors for Construction Theme
    private static final BaseColor PRIMARY_COLOR = new BaseColor(218, 165, 32); // Construction Gold
    private static final BaseColor SECONDARY_COLOR = new BaseColor(139, 69, 19); // Construction Brown
    private static final BaseColor ACCENT_COLOR = new BaseColor(255, 140, 0); // Construction Orange
    private static final BaseColor LIGHT_GRAY = new BaseColor(245, 245, 245);
    private static final BaseColor SUCCESS_COLOR = new BaseColor(34, 139, 34);
    private static final BaseColor ERROR_COLOR = new BaseColor(220, 20, 60);
    
    // Professional Fonts
    private Font titleFont;
    private Font headerFont;
    private Font subHeaderFont;
    private Font boldFont;
    private Font normalFont;
    private Font smallFont;
    private Font questionFont;
    
    /**
     * Generate construction exam PDF with professional academic formatting
     */
    public byte[] generateConstructionExamPDF(ConstructionExamDTO examData) throws DocumentException, IOException {
        // Validate input data
        if (examData == null) {
            throw new IllegalArgumentException("Exam data cannot be null");
        }
        
        // Professional A4 document with academic margins
        float topMargin = 85f, bottomMargin = 71f, leftMargin = 71f, rightMargin = 57f;
        
        Document document = new Document(PageSize.A4, leftMargin, rightMargin, topMargin + 40, bottomMargin + 40);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PdfWriter writer = null;
        boolean documentOpened = false;
        
        try {
            writer = PdfWriter.getInstance(document, baos);
            setDocumentMetadata(document, examData);
            
            ExamHeaderFooterPageEvent event = new ExamHeaderFooterPageEvent(examData);
            writer.setPageEvent(event);
            
            initializeProfessionalFonts();
            document.open();
            documentOpened = true;
            
            // Add content following academic exam structure
            addExamTitle(document, examData);
            addExamInformation(document, examData);
            addExamInstructions(document, examData);
            
            // Only add new page if we have sections or documents to show
            if ((examData.getSections() != null && !examData.getSections().isEmpty()) ||
                (examData.getTechnicalDocuments() != null && !examData.getTechnicalDocuments().isEmpty()) ||
                (examData.getReferences() != null && !examData.getReferences().isEmpty())) {
                document.newPage();
            }
            
            addExamSections(document, examData);
            addTechnicalDocumentsEnhanced(document, examData);
            addReferences(document, examData);
            
        } catch (Exception e) {
            log.error("Error generating construction exam PDF", e);
            throw new DocumentException("Failed to generate PDF: " + e.getMessage(), e);
        } finally {
            if (documentOpened && document.isOpen()) {
                try {
                    document.close();
                } catch (Exception e) {
                    log.warn("Error closing document", e);
                }
            }
        }
        
        return baos.toByteArray();
    }
    
    private void setDocumentMetadata(Document document, ConstructionExamDTO examData) {
        try {
            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            String formattedDate = examData.getExamDate() != null ? 
                examData.getExamDate().format(dateFormatter) : "Date non spécifiée";
            
            String title = (examData.getExamTitle() != null ? examData.getExamTitle() : "Examen de Construction") + " - " + formattedDate;
            String author = examData.getInstitutionName() != null ? examData.getInstitutionName() : DEFAULT_INSTITUTION;
            String subject = (examData.getSpecialty() != null ? examData.getSpecialty() : "Construction") + 
                           " - " + (examData.getLevel() != null ? examData.getLevel() : "Niveau non spécifié");
            String keywords = "examen, construction, bâtiment, " + 
                           (examData.getLevel() != null ? examData.getLevel().toLowerCase() : "formation");
            
            document.addTitle(title);
            document.addAuthor(author);
            document.addSubject(subject);
            document.addKeywords(keywords);
            document.addCreator("BOUDA MED Construction Exam Generator");
        } catch (Exception e) {
            log.warn("Error setting document metadata", e);
            // Set basic metadata as fallback
            document.addTitle("Examen de Construction");
            document.addAuthor(DEFAULT_INSTITUTION);
            document.addCreator("BOUDA MED Construction Exam Generator");
        }
    }
    
    private void initializeProfessionalFonts() throws DocumentException {
        titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20, PRIMARY_COLOR);
        headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, SECONDARY_COLOR);
        subHeaderFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, SECONDARY_COLOR);
        boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, BaseColor.BLACK);
        normalFont = FontFactory.getFont(FontFactory.HELVETICA, 11, BaseColor.BLACK);
        smallFont = FontFactory.getFont(FontFactory.HELVETICA, 10, BaseColor.GRAY);
        questionFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, BaseColor.BLACK);
    }
    
    private void addExamTitle(Document document, ConstructionExamDTO examData) throws DocumentException {
        PdfPTable headerTable = new PdfPTable(2);
        headerTable.setWidthPercentage(100);
        headerTable.setWidths(new float[]{1, 3});
        headerTable.setSpacingAfter(20);
        
        // Logo cell
        PdfPCell logoCell = new PdfPCell();
        logoCell.setBorder(Rectangle.NO_BORDER);
        logoCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        logoCell.setHorizontalAlignment(Element.ALIGN_CENTER);
        logoCell.setPadding(10);
        logoCell.addElement(new Paragraph("[LOGO]", smallFont));
        headerTable.addCell(logoCell);
        
        // Title cell
        PdfPCell titleCell = new PdfPCell();
        titleCell.setBorder(Rectangle.NO_BORDER);
        titleCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        titleCell.setPadding(10);
        
        String institutionName = examData.getInstitutionName() != null ? 
                                examData.getInstitutionName() : DEFAULT_INSTITUTION;
        Paragraph institution = new Paragraph(institutionName, headerFont);
        institution.setAlignment(Element.ALIGN_CENTER);
        titleCell.addElement(institution);
        
        String examTitle = examData.getExamTitle() != null ? examData.getExamTitle() : "EXAMEN DE CONSTRUCTION";
        Paragraph examTitlePara = new Paragraph(examTitle, titleFont);
        examTitlePara.setAlignment(Element.ALIGN_CENTER);
        examTitlePara.setSpacingBefore(10);
        titleCell.addElement(examTitlePara);
        
        String specialty = examData.getSpecialty() != null ? examData.getSpecialty() : "Construction";
        String level = examData.getLevel() != null ? examData.getLevel() : "Formation Professionnelle";
        String specialtyLevel = specialty + " - " + level;
        Paragraph specialtyPara = new Paragraph(specialtyLevel, subHeaderFont);
        specialtyPara.setAlignment(Element.ALIGN_CENTER);
        specialtyPara.setSpacingBefore(5);
        titleCell.addElement(specialtyPara);
        
        headerTable.addCell(titleCell);
        document.add(headerTable);
        
        // Professional separation line
        addSeparationLine(document, PRIMARY_COLOR);
    }
    
    private void addExamInformation(Document document, ConstructionExamDTO examData) throws DocumentException {
        PdfPTable infoTable = createStyledTable(2, new float[]{1, 2});
        infoTable.setSpacingBefore(15);
        infoTable.setSpacingAfter(15);
        
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
        
        // Add exam information with null checks
        String examType = examData.getExamType() != null ? examData.getExamType() : "Non spécifié";
        addTableRow(infoTable, "Type d'examen :", examType, boldFont, normalFont);
        
        String examDate = examData.getExamDate() != null ? 
            examData.getExamDate().format(dateFormatter) : "Date non spécifiée";
        addTableRow(infoTable, "Date :", examDate, boldFont, normalFont);
        
        String startTime = examData.getStartTime() != null ? 
            examData.getStartTime().format(timeFormatter) : "Non spécifiée";
        addTableRow(infoTable, "Heure de début :", startTime, boldFont, normalFont);
        
        String endTime = examData.getEndTime() != null ? 
            examData.getEndTime().format(timeFormatter) : "Non spécifiée";
        addTableRow(infoTable, "Heure de fin :", endTime, boldFont, normalFont);
        
        String duration = examData.getDuration() != null ? 
            examData.getDuration() + " minutes" : "Non spécifiée";
        addTableRow(infoTable, "Durée :", duration, boldFont, normalFont);
        
        String location = examData.getLocation() != null ? examData.getLocation() : "À déterminer";
        addTableRow(infoTable, "Lieu :", location, boldFont, normalFont);
        
        if (examData.getGradingInfo() != null && examData.getGradingInfo().getTotalPoints() != null) {
            addTableRow(infoTable, "Total points :", examData.getGradingInfo().getTotalPoints() + " points", boldFont, normalFont);
        }
        
        document.add(infoTable);
    }
    
    private void addExamInstructions(Document document, ConstructionExamDTO examData) throws DocumentException {
        if (examData.getInstructions() == null) return;
        
        Paragraph instructionsHeader = new Paragraph("INSTRUCTIONS GÉNÉRALES", headerFont);
        instructionsHeader.setAlignment(Element.ALIGN_LEFT);
        instructionsHeader.setSpacingBefore(15);
        instructionsHeader.setSpacingAfter(10);
        document.add(instructionsHeader);
        
        ConstructionExamDTO.ExamInstructions instructions = examData.getInstructions();
        
        if (instructions.getGeneralInstructions() != null) {
            Paragraph generalInstr = new Paragraph(instructions.getGeneralInstructions(), normalFont);
            generalInstr.setAlignment(Element.ALIGN_JUSTIFIED);
            generalInstr.setSpacingAfter(10);
            document.add(generalInstr);
        }
        
        // Important notices
        if (instructions.getCalculatorAllowed() != null || instructions.getDocumentsAllowed() != null) {
            PdfPTable noticesTable = createStyledTable(2, new float[]{1, 1});
            noticesTable.setSpacingBefore(10);
            
            if (instructions.getCalculatorAllowed() != null) {
                String calculatorStatus = instructions.getCalculatorAllowed() ? "AUTORISÉE" : "INTERDITE";
                BaseColor statusColor = instructions.getCalculatorAllowed() ? SUCCESS_COLOR : ERROR_COLOR;
                addHighlightedTableRow(noticesTable, "Calculatrice :", calculatorStatus, boldFont, normalFont, statusColor);
            }
            
            if (instructions.getDocumentsAllowed() != null) {
                String documentsStatus = instructions.getDocumentsAllowed() ? "AUTORISÉS" : "INTERDITS";
                BaseColor statusColor = instructions.getDocumentsAllowed() ? SUCCESS_COLOR : ERROR_COLOR;
                addHighlightedTableRow(noticesTable, "Documents :", documentsStatus, boldFont, normalFont, statusColor);
            }
            
            document.add(noticesTable);
        }
    }
    
    private void addExamSections(Document document, ConstructionExamDTO examData) throws DocumentException {
        if (examData.getSections() == null || examData.getSections().isEmpty()) return;
        
        for (ConstructionExamDTO.ExamSection section : examData.getSections()) {
            addSection(document, section);
        }
    }
    
    private void addSection(Document document, ConstructionExamDTO.ExamSection section) throws DocumentException {
        Paragraph sectionHeader = new Paragraph(
            "SECTION " + section.getSectionNumber() + " : " + section.getSectionTitle(), 
            headerFont
        );
        sectionHeader.setAlignment(Element.ALIGN_LEFT);
        sectionHeader.setSpacingBefore(20);
        sectionHeader.setSpacingAfter(10);
        document.add(sectionHeader);
        
        PdfPTable sectionInfoTable = createStyledTable(3, new float[]{1, 1, 1});
        sectionInfoTable.setSpacingAfter(10);
        
        addTableRow(sectionInfoTable, "Points :", section.getTotalPoints() + " pts", boldFont, normalFont);
        addTableRow(sectionInfoTable, "Durée estimée :", section.getEstimatedDuration() + " min", boldFont, normalFont);
        addTableRow(sectionInfoTable, "Difficulté :", section.getDifficulty(), boldFont, normalFont);
        
        document.add(sectionInfoTable);
        
        if (section.getSectionDescription() != null) {
            Paragraph description = new Paragraph(section.getSectionDescription(), normalFont);
            description.setAlignment(Element.ALIGN_JUSTIFIED);
            description.setSpacingAfter(15);
            document.add(description);
        }
        
        if (section.getQuestions() != null) {
            for (ConstructionExamDTO.Question question : section.getQuestions()) {
                addQuestion(document, question);
            }
        }
    }
    
    private void addQuestion(Document document, ConstructionExamDTO.Question question) throws DocumentException {
        Paragraph questionPara = new Paragraph();
        questionPara.add(new Chunk("Question " + question.getQuestionNumber() + " : ", questionFont));
        questionPara.add(new Chunk("(" + question.getPoints() + " points) ", smallFont));
        questionPara.add(new Chunk(question.getQuestionText(), normalFont));
        questionPara.setSpacingBefore(15);
        questionPara.setSpacingAfter(10);
        document.add(questionPara);
        
        if (question.getContext() != null) {
            Paragraph context = new Paragraph("Contexte : " + question.getContext(), normalFont);
            context.setIndentationLeft(20);
            context.setSpacingAfter(10);
            document.add(context);
        }
        
        // Add figures/images if available
        if (question.getFigures() != null && !question.getFigures().isEmpty()) {
            addQuestionFigures(document, question.getFigures());
        }
        
        if ("MULTIPLE_CHOICE".equals(question.getQuestionType()) && question.getChoices() != null) {
            for (ConstructionExamDTO.Choice choice : question.getChoices()) {
                Paragraph choicePara = new Paragraph();
                choicePara.add(new Chunk("☐ ", normalFont));
                choicePara.add(new Chunk(choice.getChoiceText(), normalFont));
                choicePara.setIndentationLeft(30);
                choicePara.setSpacingAfter(5);
                document.add(choicePara);
            }
        } else {
            addAnswerSpace(document, question.getQuestionType());
        }
    }
    
    private void addAnswerSpace(Document document, String questionType) throws DocumentException {
        int lines = getAnswerLines(questionType);
        for (int i = 0; i < lines; i++) {
            Paragraph answerLine = new Paragraph("_".repeat(80), smallFont);
            answerLine.setSpacingAfter(8);
            document.add(answerLine);
        }
    }
    
    private int getAnswerLines(String questionType) {
        switch (questionType) {
            case "SHORT_ANSWER":
            case "TRUE_FALSE":
            case "CALCULATION":
                return 3;
            case "LONG_ANSWER":
                return 8;
            default:
                return 5;
        }
    }
    
    private void addTechnicalDocuments(Document document, ConstructionExamDTO examData) throws DocumentException {
        if (examData.getTechnicalDocuments() == null || examData.getTechnicalDocuments().isEmpty()) return;
        
        document.newPage();
        
        Paragraph documentsHeader = new Paragraph("DOCUMENTS TECHNIQUES", headerFont);
        documentsHeader.setAlignment(Element.ALIGN_CENTER);
        documentsHeader.setSpacingAfter(20);
        document.add(documentsHeader);
        
        for (ConstructionExamDTO.TechnicalDocument doc : examData.getTechnicalDocuments()) {
            Paragraph docTitle = new Paragraph(doc.getDocumentTitle() + " (" + doc.getDocumentType() + ")", boldFont);
            docTitle.setSpacingBefore(15);
            document.add(docTitle);
            
            if (doc.getDescription() != null) {
                Paragraph docDescription = new Paragraph(doc.getDescription(), normalFont);
                docDescription.setIndentationLeft(20);
                docDescription.setSpacingAfter(10);
                document.add(docDescription);
            }
        }
    }
    
    private void addReferences(Document document, ConstructionExamDTO examData) throws DocumentException {
        if (examData.getReferences() == null || examData.getReferences().isEmpty()) return;
        
        Paragraph referencesHeader = new Paragraph("RÉFÉRENCES", headerFont);
        referencesHeader.setSpacingBefore(20);
        referencesHeader.setSpacingAfter(15);
        document.add(referencesHeader);
        
        for (ConstructionExamDTO.Reference ref : examData.getReferences()) {
            Paragraph refPara = new Paragraph();
            refPara.add(new Chunk("• ", boldFont));
            refPara.add(new Chunk(ref.getTitle(), boldFont));
            if (ref.getAuthor() != null) {
                refPara.add(new Chunk(" - " + ref.getAuthor(), normalFont));
            }
            refPara.setSpacingAfter(5);
            document.add(refPara);
        }
    }
    
    // Helper methods
    private PdfPTable createStyledTable(int columns, float[] widths) throws DocumentException {
        PdfPTable table = new PdfPTable(columns);
        table.setWidthPercentage(100);
        if (widths != null) {
            table.setWidths(widths);
        }
        table.setSpacingBefore(5);
        table.setSpacingAfter(5);
        return table;
    }
    
    private void addTableRow(PdfPTable table, String label, String value, Font labelFont, Font valueFont) {
        PdfPCell labelCell = new PdfPCell(new Phrase(label, labelFont));
        labelCell.setBorder(Rectangle.NO_BORDER);
        labelCell.setPadding(5);
        table.addCell(labelCell);
        
        PdfPCell valueCell = new PdfPCell(new Phrase(value, valueFont));
        valueCell.setBorder(Rectangle.NO_BORDER);
        valueCell.setPadding(5);
        table.addCell(valueCell);
    }
    
    private void addHighlightedTableRow(PdfPTable table, String label, String value, Font labelFont, Font valueFont, BaseColor highlightColor) {
        addTableRow(table, label, value, labelFont, valueFont);
        // Additional highlighting logic would go here
    }
    
    private void addSeparationLine(Document document, BaseColor color) throws DocumentException {
        PdfPTable separationLine = new PdfPTable(1);
        separationLine.setWidthPercentage(100);
        PdfPCell lineCell = new PdfPCell();
        lineCell.setBorder(Rectangle.NO_BORDER);
        lineCell.setBorderWidthBottom(2f);
        lineCell.setBorderColorBottom(color);
        lineCell.setFixedHeight(10f);
        separationLine.addCell(lineCell);
        document.add(separationLine);
    }
    
    public String generateExamFilename(ConstructionExamDTO examData) {
        try {
            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyyMMdd");
            String formattedDate = examData.getExamDate() != null ? 
                examData.getExamDate().format(dateFormatter) : 
                LocalDate.now().format(dateFormatter);
            
            String examTitle = examData.getExamTitle() != null ? examData.getExamTitle() : "Examen";
            String level = examData.getLevel() != null ? examData.getLevel() : "Formation";
            
            String cleanTitle = examTitle
                .replaceAll("[^a-zA-Z0-9\\s]", "")
                .replaceAll("\\s+", "_")
                .substring(0, Math.min(30, examTitle.replaceAll("[^a-zA-Z0-9\\s]", "").length()));
            
            return String.format("EXAMEN_%s_%s_%s.pdf", level, cleanTitle, formattedDate);
        } catch (Exception e) {
            log.warn("Error generating filename, using default", e);
            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyyMMdd");
            String formattedDate = LocalDate.now().format(dateFormatter);
            return String.format("EXAMEN_CONSTRUCTION_%s.pdf", formattedDate);
        }
    }
    
    /**
     * Add figures/images to a question
     */
    private void addQuestionFigures(Document document, List<String> figures) throws DocumentException {
        for (String figurePath : figures) {
            try {
                addImageToDocument(document, figurePath);
            } catch (Exception e) {
                log.warn("Could not load figure: {}", figurePath, e);
                // Add placeholder for missing image
                addImagePlaceholder(document, figurePath);
            }
        }
    }
    
    /**
     * Add an image to the document with proper scaling and positioning
     */
    private void addImageToDocument(Document document, String imagePath) throws DocumentException, IOException {
        try {
            Image image;
            
            // Try to load image from different sources
            if (imagePath.startsWith("http")) {
                // URL image
                image = Image.getInstance(imagePath);
            } else {
                // Local file path
                if (Files.exists(Paths.get(imagePath))) {
                    image = Image.getInstance(imagePath);
                } else {
                    // Try relative to uploads directory
                    String uploadsPath = System.getProperty("user.dir") + "/uploads/" + imagePath;
                    if (Files.exists(Paths.get(uploadsPath))) {
                        image = Image.getInstance(uploadsPath);
                    } else {
                        throw new IOException("Image file not found: " + imagePath);
                    }
                }
            }
            
            // Scale image to fit page width with margins
            float maxWidth = document.getPageSize().getWidth() - document.leftMargin() - document.rightMargin() - 40;
            float maxHeight = 200f; // Maximum height for question images
            
            if (image.getWidth() > maxWidth) {
                float scaleFactor = maxWidth / image.getWidth();
                image.scalePercent(scaleFactor * 100);
            }
            
            if (image.getScaledHeight() > maxHeight) {
                float scaleFactor = maxHeight / image.getScaledHeight();
                image.scalePercent(scaleFactor * 100);
            }
            
            // Center the image
            image.setAlignment(Element.ALIGN_CENTER);
            image.setSpacingBefore(10);
            image.setSpacingAfter(10);
            
            document.add(image);
            
        } catch (Exception e) {
            log.error("Error adding image to document: {}", imagePath, e);
            addImagePlaceholder(document, imagePath);
        }
    }
    
    /**
     * Add placeholder for missing or failed images
     */
    private void addImagePlaceholder(Document document, String imagePath) throws DocumentException {
        PdfPTable placeholderTable = createStyledTable(1, new float[]{1});
        placeholderTable.setSpacingBefore(10);
        placeholderTable.setSpacingAfter(10);
        
        PdfPCell placeholderCell = new PdfPCell();
        placeholderCell.setFixedHeight(150f);
        placeholderCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        placeholderCell.setHorizontalAlignment(Element.ALIGN_CENTER);
        placeholderCell.setBackgroundColor(LIGHT_GRAY);
        placeholderCell.setBorderColor(BaseColor.GRAY);
        
        Paragraph placeholder = new Paragraph(
            "[Figure: " + Paths.get(imagePath).getFileName() + "]\n" +
            "Image non disponible", 
            smallFont
        );
        placeholder.setAlignment(Element.ALIGN_CENTER);
        placeholderCell.addElement(placeholder);
        
        placeholderTable.addCell(placeholderCell);
        document.add(placeholderTable);
    }
    
    /**
     * Enhanced technical documents section with better image handling
     */
    private void addTechnicalDocumentsEnhanced(Document document, ConstructionExamDTO examData) throws DocumentException {
        if (examData.getTechnicalDocuments() == null || examData.getTechnicalDocuments().isEmpty()) return;
        
        document.newPage();
        
        Paragraph documentsHeader = new Paragraph("DOCUMENTS TECHNIQUES", headerFont);
        documentsHeader.setAlignment(Element.ALIGN_CENTER);
        documentsHeader.setSpacingAfter(20);
        document.add(documentsHeader);
        
        for (ConstructionExamDTO.TechnicalDocument doc : examData.getTechnicalDocuments()) {
            Paragraph docTitle = new Paragraph(doc.getDocumentTitle() + " (" + doc.getDocumentType() + ")", boldFont);
            docTitle.setSpacingBefore(15);
            document.add(docTitle);
            
            if (doc.getDescription() != null) {
                Paragraph docDescription = new Paragraph(doc.getDescription(), normalFont);
                docDescription.setIndentationLeft(20);
                docDescription.setSpacingAfter(10);
                document.add(docDescription);
            }
            
            // Try to load and display the actual technical document/image
            if (doc.getFilePath() != null && !doc.getFilePath().isEmpty()) {
                try {
                    addTechnicalDocumentImage(document, doc);
                } catch (Exception e) {
                    log.warn("Could not load technical document: {}", doc.getFilePath(), e);
                    addTechnicalDocumentPlaceholder(document, doc);
                }
            } else {
                addTechnicalDocumentPlaceholder(document, doc);
            }
        }
    }
    
    /**
     * Add technical document image with larger size for technical drawings
     */
    private void addTechnicalDocumentImage(Document document, ConstructionExamDTO.TechnicalDocument doc) throws DocumentException, IOException {
        try {
            Image image = Image.getInstance(doc.getFilePath());
            
            // Technical documents can be larger than question figures
            float maxWidth = document.getPageSize().getWidth() - document.leftMargin() - document.rightMargin() - 20;
            float maxHeight = 400f; // Larger height for technical documents
            
            if (image.getWidth() > maxWidth) {
                float scaleFactor = maxWidth / image.getWidth();
                image.scalePercent(scaleFactor * 100);
            }
            
            if (image.getScaledHeight() > maxHeight) {
                float scaleFactor = maxHeight / image.getScaledHeight();
                image.scalePercent(scaleFactor * 100);
            }
            
            image.setAlignment(Element.ALIGN_CENTER);
            image.setSpacingBefore(10);
            image.setSpacingAfter(15);
            
            document.add(image);
            
        } catch (Exception e) {
            throw new IOException("Failed to load technical document image: " + doc.getFilePath(), e);
        }
    }
    
    /**
     * Add placeholder for technical documents
     */
    private void addTechnicalDocumentPlaceholder(Document document, ConstructionExamDTO.TechnicalDocument doc) throws DocumentException {
        PdfPTable docTable = createStyledTable(1, new float[]{1});
        docTable.setSpacingBefore(10);
        docTable.setSpacingAfter(15);
        
        PdfPCell docCell = new PdfPCell();
        docCell.setFixedHeight(300f);
        docCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        docCell.setHorizontalAlignment(Element.ALIGN_CENTER);
        docCell.setBackgroundColor(LIGHT_GRAY);
        docCell.setBorderColor(BaseColor.GRAY);
        docCell.setBorderWidth(2f);
        
        Paragraph docPlaceholder = new Paragraph();
        docPlaceholder.add(new Chunk("📋 " + doc.getDocumentType() + "\n\n", subHeaderFont));
        docPlaceholder.add(new Chunk(doc.getDocumentTitle() + "\n\n", boldFont));
        
        if (doc.getUsage() != null) {
            docPlaceholder.add(new Chunk("Usage: " + doc.getUsage() + "\n\n", smallFont));
        }
        
        docPlaceholder.add(new Chunk("[Document technique non affiché]", smallFont));
        docPlaceholder.setAlignment(Element.ALIGN_CENTER);
        
        docCell.addElement(docPlaceholder);
        docTable.addCell(docCell);
        document.add(docTable);
    }
    
    class ExamHeaderFooterPageEvent extends PdfPageEventHelper {
        private ConstructionExamDTO examData;
        
        public ExamHeaderFooterPageEvent(ConstructionExamDTO data) {
            this.examData = data;
        }
        
        @Override
        public void onEndPage(PdfWriter writer, Document document) {
            try {
                PdfPTable header = new PdfPTable(3);
                header.setWidths(new float[]{1, 2, 1});
                header.setTotalWidth(document.getPageSize().getWidth() - document.leftMargin() - document.rightMargin());
                header.setLockedWidth(true);
                
                // Left header cell
                String level = examData.getLevel() != null ? examData.getLevel() : "Formation";
                PdfPCell leftCell = new PdfPCell(new Phrase(level, smallFont));
                leftCell.setBorder(Rectangle.NO_BORDER);
                leftCell.setHorizontalAlignment(Element.ALIGN_LEFT);
                header.addCell(leftCell);
                
                // Center header cell
                String examTitle = examData.getExamTitle() != null ? examData.getExamTitle() : "Examen de Construction";
                PdfPCell centerCell = new PdfPCell(new Phrase(examTitle, smallFont));
                centerCell.setBorder(Rectangle.NO_BORDER);
                centerCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                header.addCell(centerCell);
                
                // Right header cell
                String dateText = "";
                if (examData.getExamDate() != null) {
                    DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                    dateText = examData.getExamDate().format(dateFormatter);
                } else {
                    dateText = "Date non spécifiée";
                }
                PdfPCell rightCell = new PdfPCell(new Phrase(dateText, smallFont));
                rightCell.setBorder(Rectangle.NO_BORDER);
                rightCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
                header.addCell(rightCell);
                
                header.writeSelectedRows(0, -1, document.leftMargin(), 
                    document.getPageSize().getHeight() - document.topMargin() + 20, writer.getDirectContent());
                
            } catch (Exception e) {
                log.error("Error adding header/footer", e);
            }
        }
    }
}