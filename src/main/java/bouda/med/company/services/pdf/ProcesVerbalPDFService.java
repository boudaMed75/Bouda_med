package bouda.med.company.services.pdf;

import bouda.med.company.DTO.meeting.ProcesVerbalDTO;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Service for generating professional PDF meeting minutes (Procès-Verbal)
 * with enterprise-grade design and branding
 */
@Service
@Slf4j
public class ProcesVerbalPDFService {

    // Company Information
    private static final String COMPANY_NAME = "BOUDA MED COMPANY";
    private static final String COMPANY_ADDRESS = "123 Avenue Mohammed V, Casablanca 20000, Maroc";
    private static final String COMPANY_PHONE = "+212 5 22 XX XX XX";
    private static final String COMPANY_EMAIL = "contact@boudamed.com";
    private static final String COMPANY_WEBSITE = "www.boudamed.com";
    
    // Colors
    private static final BaseColor PRIMARY_COLOR = new BaseColor(41, 128, 185); // Professional Blue
    private static final BaseColor SECONDARY_COLOR = new BaseColor(52, 73, 94); // Dark Blue-Gray
    private static final BaseColor ACCENT_COLOR = new BaseColor(231, 76, 60); // Red for emphasis
    private static final BaseColor LIGHT_GRAY = new BaseColor(236, 240, 241);
    private static final BaseColor SUCCESS_COLOR = new BaseColor(39, 174, 96);
    private static final BaseColor WARNING_COLOR = new BaseColor(243, 156, 18);
    
    // Fonts
    private Font titleFont;
    private Font headerFont;
    private Font subHeaderFont;
    private Font boldFont;
    private Font normalFont;
    private Font smallFont;
    
    public byte[] generateProcesVerbalPDF(ProcesVerbalDTO pvData) throws DocumentException, IOException {
        // Professional A4 document with precise margins
        // Top: 2.5cm, Bottom: 2.5cm, Left: 3.0cm (for binding), Right: 2.0cm
        float topMargin = 71f;    // 2.5cm = 71 points
        float bottomMargin = 71f; // 2.5cm = 71 points
        float leftMargin = 85f;   // 3.0cm = 85 points (important for binding)
        float rightMargin = 57f;  // 2.0cm = 57 points
        
        Document document = new Document(PageSize.A4, leftMargin, rightMargin, topMargin + 50, bottomMargin + 50);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        
        try {
            PdfWriter writer = PdfWriter.getInstance(document, baos);
            
            // Set document metadata according to professional standards
            setDocumentMetadata(document, pvData);
            
            // Set up header and footer with precise positioning and data context
            HeaderFooterPageEvent event = new HeaderFooterPageEvent(pvData);
            writer.setPageEvent(event);
            
            initializeProfessionalFonts();
            document.open();
            
            // Add content following correct professional structure order
            addDocumentTitle(document, pvData);
            addMeetingInfo(document, pvData);
            addParticipants(document, pvData);
            addNewPage(document);

            addIntroductionAndAgenda(document, pvData);
            
            addProjectsOverview(document, pvData);        // Section 1
            addMeetingSchedule(document, pvData);         // Section 2 (moved from end)
            addWeeklyMonitoring(document, pvData);        // Section 3
            addModuleReviews(document, pvData);           // Section 4
            addActionItems(document, pvData);             // Section 5 (Decisions & Actions)
            addSignatures(document, pvData);
            
        } finally {
            document.close();
        }
        
        return baos.toByteArray();
    }
    
    /**
     * Set professional PDF metadata according to standards
     */
    private void setDocumentMetadata(Document document, ProcesVerbalDTO pvData) {
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String formattedDate = pvData.getMeetingDate().format(dateFormatter);
        
        // Professional metadata for document properties
        document.addTitle("PV Réunion " + pvData.getMeetingSubject() + " - " + formattedDate);
        document.addAuthor(COMPANY_NAME);
        document.addSubject(pvData.getMeetingSubject());
        document.addKeywords("PV, réunion, " + pvData.getMeetingSubject().toLowerCase() + ", " + formattedDate + ", décisions, actions");
        document.addCreator("BOUDA MED Company PDF Generator");
        document.addCreationDate();
    }
    
    /**
     * Initialize professional fonts according to standards:
     * - Arial 11pt for body text (professional standard)
     * - Proper sizing hierarchy for headers
     * - Line spacing equivalent to 1.15 (16pt leading for 11pt font)
     */
    private void initializeProfessionalFonts() throws DocumentException, IOException {
        // Professional fonts with exact specifications
        // Arial 11pt for body text (professional standard)
        titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, PRIMARY_COLOR);
        headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, SECONDARY_COLOR);
        subHeaderFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, SECONDARY_COLOR);
        boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, BaseColor.BLACK); // Arial 11pt equivalent
        normalFont = FontFactory.getFont(FontFactory.HELVETICA, 11, BaseColor.BLACK);     // Arial 11pt standard
        smallFont = FontFactory.getFont(FontFactory.HELVETICA, 10, BaseColor.GRAY);       // Table text (1pt smaller)
    }
    
    private void addDocumentTitle(Document document, ProcesVerbalDTO pvData) throws DocumentException {
        // Professional document header with complete company branding
        PdfPTable headerTable = new PdfPTable(2);
        headerTable.setWidthPercentage(100);
        headerTable.setWidths(new float[]{2, 3});
        headerTable.setSpacingAfter(20);
        
        // Logo cell with professional branding
        PdfPCell logoCell = new PdfPCell();
        logoCell.setBorder(Rectangle.NO_BORDER);
        logoCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        logoCell.setHorizontalAlignment(Element.ALIGN_LEFT);
        logoCell.setPadding(10);
        
        // Add company logo (or professional placeholder)
        addCompanyLogo(logoCell);
        headerTable.addCell(logoCell);
        
        // Title cell with professional formatting
        PdfPCell titleCell = new PdfPCell();
        titleCell.setBorder(Rectangle.NO_BORDER);
        titleCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        titleCell.setPadding(10);
        
        // Main title - Professional standard
        Paragraph mainTitle = new Paragraph("PROCÈS-VERBAL DE RÉUNION", titleFont);
        mainTitle.setAlignment(Element.ALIGN_RIGHT);
        mainTitle.setSpacingAfter(8);
        titleCell.addElement(mainTitle);
        
        // Meeting subject
        Paragraph subtitle = new Paragraph(pvData.getMeetingSubject(), headerFont);
        subtitle.setAlignment(Element.ALIGN_RIGHT);
        subtitle.setSpacingAfter(5);
        titleCell.addElement(subtitle);
        
        // Document reference - Professional standard
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyyMMdd");
        String docReference = "PV-" + pvData.getMeetingDate().format(dateFormatter) + "-" + 
                             pvData.getMeetingSubject().replaceAll("[^a-zA-Z0-9]", "").substring(0, 
                             Math.min(6, pvData.getMeetingSubject().replaceAll("[^a-zA-Z0-9]", "").length())).toUpperCase();
        
        Paragraph refParagraph = new Paragraph("Réf: " + docReference, smallFont);
        refParagraph.setAlignment(Element.ALIGN_RIGHT);
        titleCell.addElement(refParagraph);
        
        headerTable.addCell(titleCell);
        document.add(headerTable);
        
        // Professional separation line
        PdfPTable separationLine = new PdfPTable(1);
        separationLine.setWidthPercentage(100);
        PdfPCell lineCell = new PdfPCell();
        lineCell.setBorder(Rectangle.NO_BORDER);
        lineCell.setBorderWidthBottom(2f);
        lineCell.setBorderColorBottom(PRIMARY_COLOR);
        lineCell.setFixedHeight(10f);
        separationLine.addCell(lineCell);
        document.add(separationLine);
    }
    
    private void addMeetingInfo(Document document, ProcesVerbalDTO pvData) throws DocumentException {
        // Meeting information section
        PdfPTable infoTable = createStyledTable(2, new float[]{1, 2});
        infoTable.setSpacingBefore(10);
        
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
        
        addTableRow(infoTable, "Société :", COMPANY_NAME, boldFont, normalFont);
        addTableRow(infoTable, "Objet :", pvData.getMeetingSubject(), boldFont, normalFont);
        addTableRow(infoTable, "Date :", pvData.getMeetingDate().format(dateFormatter), boldFont, normalFont);
        addTableRow(infoTable, "Heure de début :", pvData.getStartTime().format(timeFormatter), boldFont, normalFont);
        addTableRow(infoTable, "Heure de fin :", pvData.getEndTime().format(timeFormatter), boldFont, normalFont);
        addTableRow(infoTable, "Lieu :", pvData.getLocation(), boldFont, normalFont);
        addTableRow(infoTable, "Animateur :", pvData.getFacilitator(), boldFont, normalFont);
        addTableRow(infoTable, "Secrétaire :", pvData.getSecretary(), boldFont, normalFont);
        
        document.add(infoTable);
    }
    
    private void addParticipants(Document document, ProcesVerbalDTO pvData) throws DocumentException {
        document.add(new Paragraph(" ", normalFont));
        
        // Attendees section
        Paragraph attendeesTitle = new Paragraph("Liste des Présents :", headerFont);
        attendeesTitle.setSpacingBefore(15);
        document.add(attendeesTitle);
        
        com.itextpdf.text.List bulletList = new com.itextpdf.text.List(com.itextpdf.text.List.UNORDERED);
        bulletList.setListSymbol(new Chunk("• ", normalFont));
        
        for (ProcesVerbalDTO.ParticipantInfo attendee : pvData.getAttendees()) {
            ListItem item = new ListItem();
            Phrase namePhrase = new Phrase(attendee.getFullName(), normalFont);
            if (attendee.getTitle() != null) {
                namePhrase.add(new Chunk(", " + attendee.getTitle(), normalFont));
            }
            item.add(namePhrase);
            bulletList.add(item);
        }
        document.add(bulletList);
        
        // Excused absences with proper formatting
        if (pvData.getExcusedAbsences() != null && !pvData.getExcusedAbsences().isEmpty()) {
            Paragraph excusedTitle = new Paragraph("Excusés :", headerFont);
            excusedTitle.setSpacingBefore(15);
            excusedTitle.setSpacingAfter(5);
            document.add(excusedTitle);
            
            com.itextpdf.text.List excusedList = new com.itextpdf.text.List(com.itextpdf.text.List.UNORDERED);
            excusedList.setListSymbol(new Chunk("• ", normalFont));
            excusedList.setIndentationLeft(20);
            
            for (ProcesVerbalDTO.ParticipantInfo excused : pvData.getExcusedAbsences()) {
                ListItem item = new ListItem();
                Phrase excusedPhrase = new Phrase(excused.getFullName(), normalFont);
                if (excused.getTitle() != null) {
                    excusedPhrase.add(new Chunk(", " + excused.getTitle(), normalFont));
                }
                if (excused.getExcuseReason() != null) {
                    excusedPhrase.add(new Chunk(" (Raison : " + excused.getExcuseReason() + ")", smallFont));
                }
                item.add(excusedPhrase);
                item.setSpacingBefore(2);
                excusedList.add(item);
            }
            document.add(excusedList);
        }
    }
    
    private void addNewPage(Document document) throws DocumentException {
        document.newPage();
    }
    
    private void addIntroductionAndAgenda(Document document, ProcesVerbalDTO pvData) throws DocumentException {
        // Professional page title with proper spacing (6pt after paragraph)
        Paragraph pageTitle = new Paragraph("1. INTRODUCTION ET ORDRE DU JOUR", headerFont);
        pageTitle.setSpacingBefore(25);
        pageTitle.setSpacingAfter(15);
        document.add(pageTitle);
        
        // Professional introduction with neutral, objective language
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd MMMM yyyy");
        String introText = String.format(
            "La présente réunion s'est tenue le %s dans les locaux de %s. " +
            "L'objectif de cette rencontre était de faire le point sur l'avancement des projets en cours, " +
            "d'évaluer les progrès réalisés par rapport au planning prévisionnel, et de définir " +
            "les actions nécessaires pour atteindre les objectifs fixés.\n\n" +
            "La réunion s'est déroulée conformément à l'ordre du jour communiqué préalablement à l'ensemble des participants.",
            pvData.getMeetingDate().format(dateFormatter),
            COMPANY_NAME
        );
        
        Paragraph intro = new Paragraph(introText, normalFont);
        intro.setSpacingBefore(10);
        intro.setSpacingAfter(17f); // 6pt after paragraph (professional standard)
        intro.setAlignment(Element.ALIGN_JUSTIFIED);
        intro.setLeading(16f); // Professional line spacing (1.15 equivalent for 11pt)
        intro.setFirstLineIndent(35f); // 1.25cm first line indent
        document.add(intro);
        
        // Professional agenda section
        Paragraph agendaTitle = new Paragraph("Ordre du jour :", subHeaderFont);
        agendaTitle.setSpacingBefore(15);
        agendaTitle.setSpacingAfter(10);
        document.add(agendaTitle);
        
        // Professional ordered list with proper formatting and indentation
        com.itextpdf.text.List orderedList = new com.itextpdf.text.List(com.itextpdf.text.List.ORDERED);
        orderedList.setNumbered(true);
        orderedList.setLettered(false);
        orderedList.setSymbolIndent(20);
        orderedList.setIndentationLeft(25);
        
        if (pvData.getAgendaItems() != null) {
            for (ProcesVerbalDTO.AgendaItem item : pvData.getAgendaItems()) {
                ListItem listItem = new ListItem(item.getTitle(), normalFont);
                listItem.setSpacingBefore(3);
                listItem.setLeading(16f); // Consistent 1.15 line spacing
                orderedList.add(listItem);
            }
        }
        document.add(orderedList);
    }
    
    private void addProjectsOverview(Document document, ProcesVerbalDTO pvData) throws DocumentException {
        Paragraph projectsTitle = new Paragraph("2. PROJETS : DATES DE DÉBUT ET DE FIN", headerFont);
        projectsTitle.setSpacingBefore(25);
        projectsTitle.setSpacingAfter(15);
        document.add(projectsTitle);
        
        if (pvData.getProjects() != null && !pvData.getProjects().isEmpty()) {
            // Professional introduction to the section
            Paragraph sectionIntro = new Paragraph(
                "Le tableau ci-dessous présente l'état d'avancement des différents projets en cours :",
                normalFont);
            sectionIntro.setSpacingAfter(10);
            sectionIntro.setAlignment(Element.ALIGN_JUSTIFIED);
            document.add(sectionIntro);
            
            PdfPTable projectTable = createStyledTable(6, new float[]{1.5f, 2.5f, 1.2f, 1.2f, 1.5f, 1.2f});
            projectTable.setSpacingBefore(10);
            
            // Header with professional formatting
            addTableHeaderRow(projectTable, new String[]{
                "Référence", "Intitulé du Projet", "Date de Début", 
                "Date de Fin Prévue", "Chef de Projet", "Statut"
            });
            
            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            
            for (ProcesVerbalDTO.ProjectInfo project : pvData.getProjects()) {
                BaseColor statusColor = getStatusColor(project.getStatus());
                
                addTableRow(projectTable, new String[]{
                    project.getReference(),
                    project.getTitle(),
                    project.getStartDate().format(dateFormatter),
                    project.getEndDate().format(dateFormatter),
                    project.getProjectManager(),
                    getStatusLabel(project.getStatus())
                }, statusColor);
            }
            
            document.add(projectTable);
        } else {
            // Professional message when no projects
            Paragraph noProjects = new Paragraph("Aucun projet n'est actuellement référencé pour cette période.", 
                FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 11, BaseColor.GRAY));
            noProjects.setAlignment(Element.ALIGN_CENTER);
            noProjects.setSpacingBefore(20);
            document.add(noProjects);
        }
    }
    
    private void addWeeklyMonitoring(Document document, ProcesVerbalDTO pvData) throws DocumentException {
        if (pvData.getWeeklyMonitoring() != null && !pvData.getWeeklyMonitoring().isEmpty()) {
            Paragraph monitoringTitle = new Paragraph("4. MONITORING DES SEMAINES", headerFont);
            monitoringTitle.setSpacingBefore(20);
            document.add(monitoringTitle);
            
            // Professional table with clear headers matching project references
            PdfPTable weekTable = createStyledTable(4, new float[]{1.5f, 2.5f, 2.5f, 2f});
            weekTable.setSpacingBefore(10);
            weekTable.setKeepTogether(true); // Prevent table splitting across pages
            
            // Clear headers with project references
            addTableHeaderRow(weekTable, new String[]{
                "Semaine", "PJ-2025-01 (MedPro)", "PJ-2025-02 (Catalogue)", "PJ-2025-03 (Certification)"
            });
            
            for (ProcesVerbalDTO.WeeklyMonitoring week : pvData.getWeeklyMonitoring()) {
                PdfPCell weekCell = new PdfPCell(new Phrase(week.getWeekNumber() + " (" + week.getDateRange() + ")", boldFont));
                weekCell.setBackgroundColor(LIGHT_GRAY);
                weekCell.setBorderWidth(0.5f);
                weekCell.setBorderColor(BaseColor.BLACK);
                weekCell.setPadding(6);
                weekTable.addCell(weekCell);
                
                // Add project status cells with proper formatting
                if (week.getProjectStatuses() != null && week.getProjectStatuses().size() >= 3) {
                    for (int i = 0; i < 3; i++) {
                        ProcesVerbalDTO.WeeklyProjectStatus status = week.getProjectStatuses().get(i);
                        PdfPCell cell = new PdfPCell(new Phrase(status.getDescription(), smallFont));
                        cell.setBorderWidth(0.5f);
                        cell.setBorderColor(BaseColor.BLACK);
                        cell.setPadding(6);
                        
                        if (status.getIsBlocked() != null && status.getIsBlocked()) {
                            cell.setBackgroundColor(new BaseColor(255, 235, 235)); // Light red for blocked items
                            // Add "RETARD:" prefix for blocked items
                            cell = new PdfPCell(new Phrase("RETARD: " + status.getDescription(), 
                                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, ACCENT_COLOR)));
                            cell.setBackgroundColor(new BaseColor(255, 235, 235));
                            cell.setBorderWidth(0.5f);
                            cell.setBorderColor(BaseColor.BLACK);
                            cell.setPadding(6);
                        }
                        weekTable.addCell(cell);
                    }
                } else {
                    // Fill empty cells with proper formatting
                    for (int i = 0; i < 3; i++) {
                        PdfPCell emptyCell = new PdfPCell(new Phrase("---", smallFont));
                        emptyCell.setBorderWidth(0.5f);
                        emptyCell.setBorderColor(BaseColor.BLACK);
                        emptyCell.setPadding(6);
                        emptyCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                        weekTable.addCell(emptyCell);
                    }
                }
            }
            
            document.add(weekTable);
        }
    }
    
    private void addModuleReviews(Document document, ProcesVerbalDTO pvData) throws DocumentException {
        if (pvData.getModuleReviews() != null && !pvData.getModuleReviews().isEmpty()) {
            document.newPage();
            
            Paragraph moduleTitle = new Paragraph("5. REVUE DÉTAILLÉE PAR MODULE ET SOUS-MODULES", headerFont);
            moduleTitle.setSpacingBefore(20);
            document.add(moduleTitle);
            
            for (ProcesVerbalDTO.ModuleReview module : pvData.getModuleReviews()) {
                // Module header
                Paragraph moduleHeader = new Paragraph("Module : " + module.getModuleName(), subHeaderFont);
                moduleHeader.setSpacingBefore(15);
                document.add(moduleHeader);
                
                if (module.getModuleDescription() != null) {
                    Paragraph description = new Paragraph(module.getModuleDescription(), normalFont);
                    description.setSpacingBefore(5);
                    document.add(description);
                }
                
                // Sub-modules
                if (module.getSubModules() != null) {
                    com.itextpdf.text.List subModuleList = new com.itextpdf.text.List(com.itextpdf.text.List.UNORDERED);
                    subModuleList.setListSymbol(new Chunk("• ", normalFont));
                    
                    for (ProcesVerbalDTO.SubModuleReview subModule : module.getSubModules()) {
                        ListItem item = new ListItem();
                        
                        Paragraph subModuleInfo = new Paragraph();
                        subModuleInfo.add(new Chunk("Sous-Module : " + subModule.getName(), boldFont));
                        subModuleInfo.add(Chunk.NEWLINE);
                        subModuleInfo.add(new Chunk("Statut : " + subModule.getStatus(), normalFont));
                        
                        if (subModule.getCompletionPercentage() != null) {
                            subModuleInfo.add(new Chunk(" (" + subModule.getCompletionPercentage() + "%)", normalFont));
                        }
                        
                        if (subModule.getDescription() != null) {
                            subModuleInfo.add(Chunk.NEWLINE);
                            subModuleInfo.add(new Chunk(subModule.getDescription(), normalFont));
                        }
                        
                        if (subModule.getBlocker() != null) {
                            subModuleInfo.add(Chunk.NEWLINE);
                            subModuleInfo.add(new Chunk("Bloquant : " + subModule.getBlocker(), 
                                FontFactory.getFont(FontFactory.HELVETICA, 9, ACCENT_COLOR)));
                        }
                        
                        item.add(subModuleInfo);
                        subModuleList.add(item);
                    }
                    
                    document.add(subModuleList);
                }
            }
        }
    }
    
    private void addActionItems(Document document, ProcesVerbalDTO pvData) throws DocumentException {
        if (pvData.getActionItems() != null && !pvData.getActionItems().isEmpty()) {
            // Professional section title with emphasis
            Paragraph actionsTitle = new Paragraph("6. DÉCISIONS & ACTIONS À MENER (SYNTHÈSE)", headerFont);
            actionsTitle.setSpacingBefore(25);
            actionsTitle.setSpacingAfter(15);
            document.add(actionsTitle);
            
            // Professional table according to standards: Référence, Décision/Action, Responsable, Échéance, Statut
            PdfPTable actionTable = createStyledTable(5, new float[]{1f, 4f, 2f, 1.5f, 1.5f});
            actionTable.setSpacingBefore(10);
            actionTable.setKeepTogether(true); // Prevent table splitting across pages
            actionTable.setHeaderRows(1); // Repeat header on new pages if needed
            
            // Professional header with all required columns
            addTableHeaderRow(actionTable, new String[]{
                "Réf.", "Décision / Action", "Responsable", "Échéance", "Statut"
            });
            
            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            
            for (ProcesVerbalDTO.ActionItem action : pvData.getActionItems()) {
                BaseColor priorityColor = getPriorityColor(action.getPriority());
                
                // Professional row formatting
                addActionTableRow(actionTable, new String[]{
                    action.getReference(),
                    action.getAction(),
                    action.getResponsible(),
                    action.getDeadline().format(dateFormatter),
                    "À Faire" // Default status for new actions
                }, priorityColor);
            }
            
            document.add(actionTable);
            
            // Professional note about follow-up
            Paragraph followUpNote = new Paragraph("Note : Le suivi de ces actions sera effectué lors de la prochaine réunion.", 
                FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 10, BaseColor.GRAY));
            followUpNote.setSpacingBefore(10);
            followUpNote.setAlignment(Element.ALIGN_JUSTIFIED);
            document.add(followUpNote);
        }
    }
    
    private void addMeetingSchedule(Document document, ProcesVerbalDTO pvData) throws DocumentException {
        if (pvData.getNextMeetings() != null) {
            Paragraph scheduleTitle = new Paragraph("3. PLANIFICATION DES RÉUNIONS", headerFont);
            scheduleTitle.setSpacingBefore(20);
            document.add(scheduleTitle);
            
            com.itextpdf.text.List scheduleList = new com.itextpdf.text.List(com.itextpdf.text.List.UNORDERED);
            scheduleList.setListSymbol(new Chunk("• ", normalFont));
            
            ProcesVerbalDTO.MeetingSchedule schedule = pvData.getNextMeetings();
            
            if (schedule.getWeeklyTechnicalMeeting() != null) {
                scheduleList.add(new ListItem("Réunion Technique Hebdomadaire : " + 
                    schedule.getWeeklyTechnicalMeeting(), normalFont));
            }
            
            if (schedule.getMonthlyGlobalMeeting() != null) {
                scheduleList.add(new ListItem("Point Projet Global : " + 
                    schedule.getMonthlyGlobalMeeting(), normalFont));
            }
            
            if (schedule.getNextReviewMeeting() != null) {
                scheduleList.add(new ListItem("Prochaine Réunion de Revue : " + 
                    schedule.getNextReviewMeeting(), normalFont));
            }
            
            document.add(scheduleList);
        }
        
        // Next meeting
        if (pvData.getNextMeetingDate() != null) {
            Paragraph nextMeeting = new Paragraph("Prochaine réunion plénière : " + 
                pvData.getNextMeetingDate(), boldFont);
            nextMeeting.setSpacingBefore(15);
            document.add(nextMeeting);
        }
    }
    
    private void addSignatures(Document document, ProcesVerbalDTO pvData) throws DocumentException {
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
        
        Paragraph closingTime = new Paragraph("La séance est levée à " + 
            pvData.getEndTime().format(timeFormatter) + ".", normalFont);
        closingTime.setSpacingBefore(25);
        closingTime.setSpacingAfter(30);
        document.add(closingTime);
        
        // Professional signatures table with proper alignment
        PdfPTable signatureTable = new PdfPTable(2);
        signatureTable.setWidthPercentage(100);
        signatureTable.setSpacingBefore(20);
        
        // Secretary signature - Left side
        PdfPCell secretaryCell = new PdfPCell();
        secretaryCell.setBorder(Rectangle.NO_BORDER);
        secretaryCell.setVerticalAlignment(Element.ALIGN_TOP);
        secretaryCell.setPadding(15);
        
        Paragraph secretaryTitle = new Paragraph("Rédigé par :", boldFont);
        secretaryTitle.setSpacingAfter(8);
        secretaryCell.addElement(secretaryTitle);
        
        // Signature space with proper formatting
        Paragraph secretarySpace = new Paragraph("\n\n[SIGNATURE]\n", 
            FontFactory.getFont(FontFactory.HELVETICA, 9, BaseColor.LIGHT_GRAY));
        secretarySpace.setAlignment(Element.ALIGN_CENTER);
        secretaryCell.addElement(secretarySpace);
        
        Paragraph secretaryName = new Paragraph(pvData.getSecretary(), boldFont);
        secretaryName.setAlignment(Element.ALIGN_CENTER);
        secretaryCell.addElement(secretaryName);
        
        Paragraph secretaryRole = new Paragraph("Secrétaire de séance", normalFont);
        secretaryRole.setAlignment(Element.ALIGN_CENTER);
        secretaryCell.addElement(secretaryRole);
        
        // Facilitator signature - Right side
        PdfPCell facilitatorCell = new PdfPCell();
        facilitatorCell.setBorder(Rectangle.NO_BORDER);
        facilitatorCell.setVerticalAlignment(Element.ALIGN_TOP);
        facilitatorCell.setPadding(15);
        
        Paragraph facilitatorTitle = new Paragraph("Approuvé par :", boldFont);
        facilitatorTitle.setSpacingAfter(8);
        facilitatorCell.addElement(facilitatorTitle);
        
        // Signature space with proper formatting
        Paragraph facilitatorSpace = new Paragraph("\n\n[SIGNATURE]\n", 
            FontFactory.getFont(FontFactory.HELVETICA, 9, BaseColor.LIGHT_GRAY));
        facilitatorSpace.setAlignment(Element.ALIGN_CENTER);
        facilitatorCell.addElement(facilitatorSpace);
        
        Paragraph facilitatorName = new Paragraph(pvData.getFacilitator(), boldFont);
        facilitatorName.setAlignment(Element.ALIGN_CENTER);
        facilitatorCell.addElement(facilitatorName);
        
        Paragraph facilitatorRole = new Paragraph("Animateur de la réunion", normalFont);
        facilitatorRole.setAlignment(Element.ALIGN_CENTER);
        facilitatorCell.addElement(facilitatorRole);
        
        signatureTable.addCell(secretaryCell);
        signatureTable.addCell(facilitatorCell);
        
        document.add(signatureTable);
    }
    
    /**
     * Load company logo from resources
     * Place your logo file in src/main/resources/static/images/company-logo.png
     */
    private Image loadCompanyLogo() {
        try {
            // Try to load logo from classpath
            ClassPathResource logoResource = new ClassPathResource("static/images/company-logo.png");
            if (logoResource.exists()) {
                try (InputStream logoStream = logoResource.getInputStream()) {
                    byte[] logoBytes = logoStream.readAllBytes();
                    Image logo = Image.getInstance(logoBytes);
                    logo.scaleToFit(80, 60); // Scale logo to fit header
                    return logo;
                }
            }
        } catch (Exception e) {
            log.warn("Could not load company logo, using placeholder: {}", e.getMessage());
        }
        return null;
    }
    
    private void addCompanyLogo(PdfPCell logoCell) {
        try {
            Image logo = loadCompanyLogo();
            if (logo != null) {
                // Use actual logo
                logoCell.addElement(new Chunk(logo, 0, 0));
                return;
            }
        } catch (Exception e) {
            log.warn("Error adding logo image: {}", e.getMessage());
        }
        
        // Fallback to styled placeholder
        PdfPTable logoTable = new PdfPTable(1);
        logoTable.setWidthPercentage(100);
        
        PdfPCell logoPlaceholder = new PdfPCell();
        logoPlaceholder.setBorder(Rectangle.BOX);
        logoPlaceholder.setBorderColor(PRIMARY_COLOR);
        logoPlaceholder.setBorderWidth(2f);
        logoPlaceholder.setBackgroundColor(new BaseColor(248, 249, 250));
        logoPlaceholder.setFixedHeight(60f);
        logoPlaceholder.setVerticalAlignment(Element.ALIGN_MIDDLE);
        logoPlaceholder.setHorizontalAlignment(Element.ALIGN_CENTER);
        
        Paragraph logoText = new Paragraph("BOUDA MED\nCOMPANY", 
            FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, PRIMARY_COLOR));
        logoText.setAlignment(Element.ALIGN_CENTER);
        logoPlaceholder.addElement(logoText);
        
        logoTable.addCell(logoPlaceholder);
        logoCell.addElement(logoTable);
    }
    private PdfPTable createStyledTable(int columns, float[] widths) throws DocumentException {
        PdfPTable table = new PdfPTable(columns);
        table.setWidthPercentage(100);
        if (widths != null) {
            table.setWidths(widths);
        }
        table.setSpacingBefore(10);
        table.setSpacingAfter(17f); // 6pt after paragraph (professional standard)
        
        // Professional table borders (0.5pt thin borders)
        table.getDefaultCell().setBorderWidth(0.5f);
        table.getDefaultCell().setBorderColor(BaseColor.BLACK);
        
        return table;
    }
    
    private void addTableRow(PdfPTable table, String label, String value, Font labelFont, Font valueFont) {
        PdfPCell labelCell = new PdfPCell(new Phrase(label, labelFont));
        labelCell.setBackgroundColor(LIGHT_GRAY);
        labelCell.setPadding(8);
        table.addCell(labelCell);
        
        PdfPCell valueCell = new PdfPCell(new Phrase(value, valueFont));
        valueCell.setPadding(8);
        table.addCell(valueCell);
    }
    
    private void addTableHeaderRow(PdfPTable table, String[] headers) {
        for (String header : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(header, boldFont)); // Bold headers in 11pt
            cell.setBackgroundColor(new BaseColor(240, 240, 240)); // Light gray background (10-15%)
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            cell.setPadding(8);
            cell.setBorderWidth(0.5f); // Professional thin border
            cell.setBorderColor(BaseColor.BLACK);
            table.addCell(cell);
        }
    }
    
    private void addTableRow(PdfPTable table, String[] values, BaseColor backgroundColor) {
        for (String value : values) {
            PdfPCell cell = new PdfPCell(new Phrase(value, smallFont)); // Table text 1pt smaller (10pt)
            if (backgroundColor != null) {
                cell.setBackgroundColor(backgroundColor);
            }
            cell.setPadding(6);
            cell.setBorderWidth(0.5f); // Professional thin border
            cell.setBorderColor(BaseColor.BLACK);
            table.addCell(cell);
        }
    }
    
    /**
     * Professional action table row with proper formatting and precise borders
     */
    private void addActionTableRow(PdfPTable table, String[] values, BaseColor backgroundColor) {
        for (int i = 0; i < values.length; i++) {
            PdfPCell cell = new PdfPCell(new Phrase(values[i], smallFont)); // Table text 1pt smaller
            if (backgroundColor != null) {
                cell.setBackgroundColor(backgroundColor);
            }
            cell.setPadding(8);
            cell.setBorderWidth(0.5f); // Professional thin border (0.5pt)
            cell.setBorderColor(BaseColor.BLACK);
            
            // Special formatting for action description (wrap text)
            if (i == 1) { // Action description column
                cell.setNoWrap(false);
            }
            
            // Center align status and reference columns
            if (i == 0 || i == 4) { // Reference and Status columns
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            }
            
            table.addCell(cell);
        }
    }
    
    private BaseColor getStatusColor(String status) {
        switch (status.toUpperCase()) {
            case "EN_COURS":
                return new BaseColor(230, 245, 255);
            case "EN_RETARD":
                return new BaseColor(255, 235, 235);
            case "TERMINE":
                return new BaseColor(235, 255, 235);
            default:
                return BaseColor.WHITE;
        }
    }
    
    /**
     * Convert technical status to professional French labels
     */
    private String getStatusLabel(String status) {
        switch (status.toUpperCase()) {
            case "EN_COURS":
                return "En Cours";
            case "EN_RETARD":
                return "En Retard";
            case "TERMINE":
                return "Terminé";
            case "PLANIFIE":
                return "Planifié";
            case "SUSPENDU":
                return "Suspendu";
            default:
                return status;
        }
    }
    
    private BaseColor getPriorityColor(String priority) {
        if (priority == null) return BaseColor.WHITE;
        
        switch (priority.toUpperCase()) {
            case "HIGH":
                return new BaseColor(255, 235, 235);
            case "MEDIUM":
                return new BaseColor(255, 250, 235);
            case "LOW":
                return new BaseColor(235, 255, 235);
            default:
                return BaseColor.WHITE;
        }
    }
    
    /**
     * Generate professional filename according to standards
     * Format: PV_ReunionType_YYYYMMDD.pdf
     */
    public String generateProfessionalFilename(ProcesVerbalDTO pvData) {
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyyMMdd");
        String formattedDate = pvData.getMeetingDate().format(dateFormatter);
        
        // Clean subject for filename (remove special characters)
        String cleanSubject = pvData.getMeetingSubject()
            .replaceAll("[^a-zA-Z0-9\s]", "")
            .replaceAll("\s+", "")
            .substring(0, Math.min(20, pvData.getMeetingSubject().replaceAll("[^a-zA-Z0-9\s]", "").length()));
        
        return String.format("PV_%s_%s.pdf", cleanSubject, formattedDate);
    }
    class HeaderFooterPageEvent extends PdfPageEventHelper {
        private ProcesVerbalDTO pvData;
        
        public HeaderFooterPageEvent(ProcesVerbalDTO data) {
            this.pvData = data;
        }
        
        @Override
        public void onEndPage(PdfWriter writer, Document document) {
            addConsistentHeader(writer, document);
            addConsistentFooter(writer, document);
        }
        
        private void addConsistentHeader(PdfWriter writer, Document document) {
            PdfContentByte cb = writer.getDirectContent();
            
            // Header positioned at exactly 1.5cm from top edge (42.5 points)
            float headerY = PageSize.A4.getHeight() - 42.5f; // 1.5cm from top
            
            // Consistent header background rectangle across all pages
            cb.setColorFill(new BaseColor(248, 249, 250));
            cb.rectangle(document.left() - 10, headerY - 25, document.right() - document.left() + 20, 35);
            cb.fill();
            
            // Professional header line
            cb.setLineWidth(3f);
            cb.setColorStroke(PRIMARY_COLOR);
            cb.moveTo(document.left(), headerY - 5);
            cb.lineTo(document.right(), headerY - 5);
            cb.stroke();
            
            // Company name and tagline (consistent on all pages)
            ColumnText.showTextAligned(cb, Element.ALIGN_LEFT, 
                new Phrase(COMPANY_NAME, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, PRIMARY_COLOR)),
                document.left(), headerY + 10, 0);
                
            ColumnText.showTextAligned(cb, Element.ALIGN_LEFT, 
                new Phrase("Excellence in Medical Education & Technology", FontFactory.getFont(FontFactory.HELVETICA, 8, SECONDARY_COLOR)),
                document.left(), headerY - 2, 0);
                
            // Confidentiality notice (consistent position)
            ColumnText.showTextAligned(cb, Element.ALIGN_RIGHT, 
                new Phrase("CONFIDENTIEL", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8, ACCENT_COLOR)),
                document.right(), headerY + 5, 0);
        }
        
        private void addConsistentFooter(PdfWriter writer, Document document) {
            PdfContentByte cb = writer.getDirectContent();
            
            // Footer positioned at exactly 1.5cm from bottom edge (42.5 points)
            float footerY = 42.5f; // 1.5cm from bottom
            
            // Consistent footer background across all pages
            cb.setColorFill(new BaseColor(248, 249, 250));
            cb.rectangle(document.left() - 10, footerY - 5, document.right() - document.left() + 20, 50);
            cb.fill();
            
            // Professional footer line
            cb.setLineWidth(2f);
            cb.setColorStroke(PRIMARY_COLOR);
            cb.moveTo(document.left(), footerY + 40);
            cb.lineTo(document.right(), footerY + 40);
            cb.stroke();
            
            // Company information (consistent formatting)
            ColumnText.showTextAligned(cb, Element.ALIGN_LEFT,
                new Phrase(COMPANY_NAME + " - " + COMPANY_ADDRESS, 
                    FontFactory.getFont(FontFactory.HELVETICA, 8, SECONDARY_COLOR)),
                document.left(), footerY + 25, 0);
                
            ColumnText.showTextAligned(cb, Element.ALIGN_LEFT,
                new Phrase("Tél: " + COMPANY_PHONE + " | Email: " + COMPANY_EMAIL + " | Web: " + COMPANY_WEBSITE, 
                    FontFactory.getFont(FontFactory.HELVETICA, 8, SECONDARY_COLOR)),
                document.left(), footerY + 15, 0);
            
            // Page numbering (consistent format)
            ColumnText.showTextAligned(cb, Element.ALIGN_RIGHT,
                new Phrase("Page " + writer.getPageNumber(), 
                    FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, PRIMARY_COLOR)),
                document.right(), footerY + 25, 0);
                
            // Document date (use meeting date, not generation date)
            if (pvData != null && pvData.getMeetingDate() != null) {
                DateTimeFormatter dtFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                ColumnText.showTextAligned(cb, Element.ALIGN_RIGHT,
                    new Phrase("Document du: " + pvData.getMeetingDate().format(dtFormatter), 
                        FontFactory.getFont(FontFactory.HELVETICA, 7, BaseColor.GRAY)),
                    document.right(), footerY + 15, 0);
            }
            
            // Professional certification
            ColumnText.showTextAligned(cb, Element.ALIGN_RIGHT,
                new Phrase("ISO 9001:2015 Certified", 
                    FontFactory.getFont(FontFactory.HELVETICA, 7, SUCCESS_COLOR)),
                document.right(), footerY + 5, 0);
        }
    }
}