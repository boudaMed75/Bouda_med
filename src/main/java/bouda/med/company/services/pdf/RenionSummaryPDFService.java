package bouda.med.company.services.pdf;

import bouda.med.company.DTO.ModulesDTO.ModulesReDto;
import bouda.med.company.DTO.Renion.RenionResDto;
import bouda.med.company.DTO.SousModule.SousModulesResDto;
import bouda.med.company.DTO.meeting.ProcesVerbalDTO;
import bouda.med.company.DTO.projet.ProjectResDto;
import bouda.med.company.DTO.workflow.ProjectWorkflowDTO.SupervisorInfo;
import bouda.med.company.services.workflow.ProjectLaunchWorkflowService;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * Service for generating comprehensive meeting summary PDF reports
 * Including project details, modules, sub-modules, and meeting information
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class RenionSummaryPDFService {

    private final ProjectLaunchWorkflowService projectLaunchWorkflowService;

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
    private static final BaseColor MODULE_HEADER_COLOR = new BaseColor(52, 152, 219);
    private static final BaseColor SUBMODULE_COLOR = new BaseColor(155, 89, 182);

    // Fonts
    private Font titleFont;
    private Font headerFont;
    private Font subHeaderFont;
    private Font boldFont;
    private Font normalFont;
    private Font smallFont;
    private Font moduleFont;

    /**
     * Generate comprehensive meeting summary PDF
     */
    public byte[] generateRenionSummaryPDF(String renionId) throws DocumentException, IOException {
        // Get meeting summary data
        Map<String, Object> summaryData = projectLaunchWorkflowService.getMeetingSummary(renionId);

        // Professional A4 document with precise margins
        float topMargin = 71f; // 2.5cm
        float bottomMargin = 71f; // 2.5cm
        float leftMargin = 85f; // 3.0cm (for binding)
        float rightMargin = 57f; // 2.0cm

        Document document = new Document(PageSize.A4, leftMargin, rightMargin, topMargin + 50, bottomMargin + 50);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        try {
            PdfWriter writer = PdfWriter.getInstance(document, baos);

            // Set document metadata
            setDocumentMetadata(document, summaryData);

            // Set up header and footer
            HeaderFooterPageEvent event = new HeaderFooterPageEvent(summaryData);
            writer.setPageEvent(event);

            initializeFonts();
            document.open();

            // Extract data from summary
            ProjectResDto project = (ProjectResDto) summaryData.get("project");
            List<ModulesReDto> modules = (List<ModulesReDto>) summaryData.get("modules");
            List<SousModulesResDto> sousModules = (List<SousModulesResDto>) summaryData.get("sousModules");
            List<SupervisorInfo> supervisors = (List<SupervisorInfo>) summaryData.get("supervisorInfos");
            List<RenionResDto> renions = (List<RenionResDto>) summaryData.get("renionsInclue");
            String renionTitle = (String) summaryData.get("renionTitle");

            // Add content sections
            addDocumentTitle(document, renionTitle, project);
            // addProjectOverview(document, project);
            addMeetingInfo(document, project);
            addParticipants(document, supervisors);
            addNewPage(document);

            // new page
            addIntroductionAndAgenda(document, project);

            // projects infos

            addSupervisorsSection(document, supervisors);
            addNewPage(document);

            addModulesOverview(document, modules);
            addNewPage(document);

            // Add detailed module and sub-module pages
            addDetailedModuleSections(document, modules, sousModules);

            // Add meetings section
            addMeetingsSection(document, renions);

        } finally {
            document.close();
        }

        return baos.toByteArray();
    }

    private void addIntroductionAndAgenda(Document document, ProjectResDto project) throws DocumentException {
        // Professional page title with proper spacing (6pt after paragraph)
        Paragraph pageTitle = new Paragraph("1. INTRODUCTION ET ORDRE DU JOUR", headerFont);
        pageTitle.setSpacingBefore(25);
        pageTitle.setSpacingAfter(15);
        document.add(pageTitle);

        // Professional introduction with neutral, objective language
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd MMMM yyyy");
        String introText = String.format(
                "La présente réunion s'est tenue le %s dans les locaux de %s. " +
                        "L'objectif de cette rencontre était de faire le point sur l'avancement des projets en cours, "
                        +
                        "d'évaluer les progrès réalisés par rapport au planning prévisionnel, et de définir " +
                        "les actions nécessaires pour atteindre les objectifs fixés.\n\n" +
                        "La réunion s'est déroulée conformément à l'ordre du jour communiqué préalablement à l'ensemble des participants.",
                "31-08-2025",
                COMPANY_NAME);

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

        List<String> objectifs = Arrays.asList(
                "🎯 OBJECTIF PRINCIPAL: Dépasser l'année difficile depuis le 27-02-2024",
                "🔥 DÉPASSER LES 3 ÉCHECS DE PROJETS ANTÉRIEURS",
                "🛌 RÉGULATION SOMMEIL: Coucher 22h30 - Réveil 6h00 (7h30 de sommeil)",
                "📵 ROUTINE SOIR: 1h sans écran avant coucher",
                "🧘 MÉDITATION MATINALE: 15min chaque jour",
                "📓 JOURNALING QUOTIDIEN: Suivi des progrès",
                "⏰ ÉLIMINATION PROCRASTINATION: Technique Pomodoro",
                "📊 ANALYSE DES 3 ÉCHECS: Lessons learned",
                "🔄 SYSTÈME ANTI-RECHUTE: Checkpoints hebdomadaires",
                "🎓 MOYENNE GÉNÉRALE: > 15/20",
                "📖 RÉVISION ACTIVE: 3 chapitres/jour minimum",
                "✍️ RÉSUMÉS SYNTHÉTIQUES: Chaque cours",
                "👥 GROUPES D'ÉTUDE: 2 sessions/semaine",
                "📝 EXERCICES PRATIQUES: Quotidiens",
                "📅 PLANNING HEBDOMADAIRE: Détail chaque dimanche",
                "✅ SYSTÈME TRACKING: Tâches accomplies",
                "⏰ GESTION TEMPS: Règle 80/20",
                "📊 BILAN PERFORMANCE: Hebdomadaire",
                "🏋️ SPORT: 5 séances/semaine (cardio + musculation)",
                "⏰ ACTIVITÉ PHYSIQUE: 30min quotidienne",
                "🍎 MEAL PREP: Chaque dimanche",
                "💧 HYDRATION: 2L d'eau/jour minimum",
                "🚫 FAST-FOOD: Max 1x/semaine",
                "🧠 MÉDITATION: 15min quotidienne",
                "📵 DÉTOX DIGITALE: 1 jour/semaine",
                "🌳 TEMPS NATURE: 2h/semaine minimum",
                "😴 QUALITÉ SOMMEIL: Score > 85/100",
                "🇬🇧 ANGLAIS: Niveau C1 visé - TOEFL > 100/120",
                "📖 LECTURE ANGLAIS: 1 article technique/jour",
                "🎧 ÉCOUTE ANGLAIS: 2h/semaine podcasts",
                "🗣️ CONVERSATIONS ANGLAIS: 3/semaine avec natifs",
                "✍️ JOURNAL ANGLAIS: Quotidien",
                "🐍 PYTHON: Maîtrise avancée - 3 projets complets",
                "☕ JAVA: Certification OCP",
                "📊 SQL: Optimisation requêtes complexes",
                "🔗 API/REST: 5 intégrations réussies",
                "🤖 CHATGPT/CLAUDE: Prompt engineering avancé",
                "🎨 MIDJOURNEY/DALL-E: Création contenu visuel",
                "📊 DATA ANALYSIS: Pandas, NumPy, Matplotlib",
                "☁️ CLOUD AWS: Certification Cloud Practitioner",
                "⚛️ REACT/NODE.JS: 2 applications complètes",
                "🐳 DOCKER: Containerisation applications",
                "🔗 GIT AVANCÉ: Workflow professionnel",
                "🚀 CI/CD: Automatisation déploiement",
                "📋 TODO-LIST: Journalière",
                "⏰ RESPECT PLANNING: À 90%",
                "📊 TRACKING HABITUDES: Streaks",
                "🔄 ADJUSTMENTS: En temps réel",
                "🎯 OBJECTIFS ATTEINTS: Pourcentage réussite",
                "📉 POINTS AMÉLIORATION: Correctifs",
                "🚀 PROCHAINES ÉTAPES: Planning suivant",
                "🏆 CÉLÉBRATION: Petites victoires");

        // Affichage dans votre boucle
        if (objectifs != null) {
            for (String objectif : objectifs) {
                ListItem listItem = new ListItem(objectif, normalFont);
                listItem.setSpacingBefore(3);
                listItem.setLeading(16f);
                orderedList.add(listItem);
            }
        }
        document.add(orderedList);
    }

    private void projectLancedInfos(Document document, ProjectResDto project) throws DocumentException {
        // Project launch information section
        Paragraph pageTitle = new Paragraph("1. INTRODUCTION : " + project.getDescription().toLowerCase(), headerFont);
        pageTitle.setSpacingBefore(25);
        pageTitle.setSpacingAfter(15);
        document.add(pageTitle);

        // Professional introduction with neutral, objective language
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd MMMM yyyy");
        String introText = String.format(
                project.getDescription());

        Paragraph intro = new Paragraph(introText, normalFont);
        intro.setSpacingBefore(10);
        intro.setSpacingAfter(17f); // 6pt after paragraph (professional standard)
        intro.setAlignment(Element.ALIGN_JUSTIFIED);
        intro.setLeading(16f); // Professional line spacing (1.15 equivalent for 11pt)
        intro.setFirstLineIndent(35f); // 1.25cm first line indent
        document.add(intro);
    }

    private void addMeetingInfo(Document document, ProjectResDto projectResDto) throws DocumentException {
        // Meeting information section
        PdfPTable infoTable = createStyledTable(2, new float[] { 1, 2 });
        infoTable.setSpacingBefore(10);

        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

        addTableRow(infoTable, "Société :", COMPANY_NAME, boldFont, normalFont);
        addTableRow(infoTable, "Objet :", "Renion de lancement de project " + projectResDto.getName(), boldFont,
                normalFont);
        addTableRow(infoTable, "Date :", "31-08-2025", boldFont, normalFont);
        addTableRow(infoTable, "Heure de début :", "9:00", boldFont, normalFont);

        addTableRow(infoTable, "Lieu :", "trabzoun caffe officiels", boldFont, normalFont);
        addTableRow(infoTable, "Animateur :", "Mohamed Bouda Le Ower de Bouda Med Company", boldFont, normalFont);
        addTableRow(infoTable, "Secrétaire :", "Python PcJava Le chef de ancienne projects ", boldFont, normalFont);

        document.add(infoTable);
    }

    private void setDocumentMetadata(Document document, Map<String, Object> summaryData) {
        ProjectResDto project = (ProjectResDto) summaryData.get("project");
        String renionTitle = (String) summaryData.get("renionTitle");

        document.addTitle("Rapport de Réunion - " + renionTitle);
        document.addAuthor(COMPANY_NAME);
        document.addSubject("Résumé de réunion pour le projet: " + project.getName());
        document.addKeywords("réunion, projet, modules, sous-modules, " + project.getName());
        document.addCreator("BOUDA MED Company PDF Generator");
        document.addCreationDate();
    }

    private void initializeFonts() throws DocumentException, IOException {
        titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20, PRIMARY_COLOR);
        headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, SECONDARY_COLOR);
        subHeaderFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, SECONDARY_COLOR);
        moduleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 13, MODULE_HEADER_COLOR);
        boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, BaseColor.BLACK);
        normalFont = FontFactory.getFont(FontFactory.HELVETICA, 11, BaseColor.BLACK);
        smallFont = FontFactory.getFont(FontFactory.HELVETICA, 10, BaseColor.GRAY);
    }

    private void addDocumentTitle(Document document, String renionTitle, ProjectResDto project)
            throws DocumentException {
        // Professional document header
        PdfPTable headerTable = new PdfPTable(2);
        headerTable.setWidthPercentage(100);
        headerTable.setWidths(new float[] { 2, 3 });
        headerTable.setSpacingAfter(20);

        // Logo cell
        PdfPCell logoCell = new PdfPCell();
        logoCell.setBorder(Rectangle.NO_BORDER);
        logoCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        logoCell.setPadding(10);
        addCompanyLogo(logoCell);
        headerTable.addCell(logoCell);

        // Title cell
        PdfPCell titleCell = new PdfPCell();
        titleCell.setBorder(Rectangle.NO_BORDER);
        titleCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        titleCell.setPadding(10);

        Paragraph mainTitle = new Paragraph("PROCÈS-VERBAL", titleFont);
        mainTitle.setAlignment(Element.ALIGN_RIGHT);
        mainTitle.setSpacingAfter(8);
        titleCell.addElement(mainTitle);

        Paragraph subtitle = new Paragraph(renionTitle, headerFont);
        subtitle.setAlignment(Element.ALIGN_RIGHT);
        subtitle.setSpacingAfter(5);
        titleCell.addElement(subtitle);

        Paragraph projectName = new Paragraph("Projet: " + project.getName(), subHeaderFont);
        projectName.setAlignment(Element.ALIGN_RIGHT);
        titleCell.addElement(projectName);

        headerTable.addCell(titleCell);
        document.add(headerTable);

        // Professional separation line
        addSeparationLine(document);
    }

    private void addProjectOverview(Document document, ProjectResDto project) throws DocumentException {
        Paragraph sectionTitle = new Paragraph("1. APERÇU DU PROJET", headerFont);
        sectionTitle.setSpacingBefore(20);
        sectionTitle.setSpacingAfter(15);
        document.add(sectionTitle);

        PdfPTable projectTable = createStyledTable(2, new float[] { 1, 2 });
        projectTable.setSpacingBefore(10);

        addTableRow(projectTable, "ID du Projet:", project.getId(), boldFont, normalFont);
        addTableRow(projectTable, "Nom du Projet:", project.getName(), boldFont, normalFont);
        addTableRow(projectTable, "Description:", project.getDescription(), boldFont, normalFont);

        if (project.getStart_date() != null) {
            addTableRow(projectTable, "Date de Début:",
                    new java.text.SimpleDateFormat("dd/MM/yyyy").format(project.getStart_date()),
                    boldFont, normalFont);
        }

        if (project.getEnd_date() != null) {
            addTableRow(projectTable, "Date de Fin:",
                    new java.text.SimpleDateFormat("dd/MM/yyyy").format(project.getEnd_date()),
                    boldFont, normalFont);
        }

        addTableRow(projectTable, "Chef de Projet:", project.getChef(), boldFont, normalFont);

        document.add(projectTable);
    }

    private void addParticipants(Document document, List<SupervisorInfo> pvData) throws DocumentException {
        document.add(new Paragraph(" ", normalFont));

        // Attendees section
        Paragraph attendeesTitle = new Paragraph("Liste des Présents :", headerFont);
        attendeesTitle.setSpacingBefore(15);
        document.add(attendeesTitle);

        com.itextpdf.text.List bulletList = new com.itextpdf.text.List(com.itextpdf.text.List.UNORDERED);
        bulletList.setListSymbol(new Chunk("• ", normalFont));

        for (SupervisorInfo ele : pvData) {
            ListItem item = new ListItem();
            Phrase namePhrase = new Phrase(ele.getNom() + " " + ele.getPrenom(), normalFont);
            if (ele.getModuleCount() != null) {
                namePhrase.add(new Chunk(", avec " + ele.getModuleCount() + " modules encadres ", normalFont));
            }
            item.add(namePhrase);
            bulletList.add(item);
        }
        document.add(bulletList);

        // // Excused absences with proper formatting
        // if (pvData.getExcusedAbsences() != null &&
        // !pvData.getExcusedAbsences().isEmpty()) {
        // Paragraph excusedTitle = new Paragraph("Excusés :", headerFont);
        // excusedTitle.setSpacingBefore(15);
        // excusedTitle.setSpacingAfter(5);
        // document.add(excusedTitle);

        // com.itextpdf.text.List excusedList = new
        // com.itextpdf.text.List(com.itextpdf.text.List.UNORDERED);
        // excusedList.setListSymbol(new Chunk("• ", normalFont));
        // excusedList.setIndentationLeft(20);

        // for (ProcesVerbalDTO.ParticipantInfo excused : pvData.getExcusedAbsences()) {
        // ListItem item = new ListItem();
        // Phrase excusedPhrase = new Phrase(excused.getFullName(), normalFont);
        // if (excused.getTitle() != null) {
        // excusedPhrase.add(new Chunk(", " + excused.getTitle(), normalFont));
        // }
        // if (excused.getExcuseReason() != null) {
        // excusedPhrase.add(new Chunk(" (Raison : " + excused.getExcuseReason() + ")",
        // smallFont));
        // }
        // item.add(excusedPhrase);
        // item.setSpacingBefore(2);
        // excusedList.add(item);
        // }
        // document.add(excusedList);
        // }
        //

    }

    private void addSupervisorsSection(Document document, List<SupervisorInfo> supervisors) throws DocumentException {
        if (supervisors != null && !supervisors.isEmpty()) {
            Paragraph sectionTitle = new Paragraph("2. ÉQUIPE DU PROJET", headerFont);
            sectionTitle.setSpacingBefore(25);
            sectionTitle.setSpacingAfter(15);
            document.add(sectionTitle);

            PdfPTable supervisorTable = createStyledTable(4, new float[] { 2f, 2f, 2f, 1f });
            supervisorTable.setSpacingBefore(10);

            addTableHeaderRow(supervisorTable, new String[] {
                    "Nom Complet", "Email", "Rôle", "Modules"
            });

            for (SupervisorInfo supervisor : supervisors) {
                String fullName = supervisor.getNom() + " " + supervisor.getPrenom();
                addTableRow(supervisorTable, new String[] {
                        fullName,
                        supervisor.getEmail(),
                        supervisor.getRole(),
                        String.valueOf(supervisor.getModuleCount())
                });
            }

            document.add(supervisorTable);
        }
    }

    private void addModulesOverview(Document document, List<ModulesReDto> modules) throws DocumentException {
        Paragraph sectionTitle = new Paragraph("3. APERÇU DES MODULES", headerFont);
        sectionTitle.setSpacingBefore(20);
        sectionTitle.setSpacingAfter(15);
        document.add(sectionTitle);

        if (modules != null && !modules.isEmpty()) {
            PdfPTable moduleTable = createStyledTable(5, new float[] { 1.5f, 2f, 1.5f, 1.5f, 1.5f });
            moduleTable.setSpacingBefore(10);

            addTableHeaderRow(moduleTable, new String[] {
                    "ID", "Nom du Module", "Date Début", "Date Fin", "Responsable"
            });

            for (ModulesReDto module : modules) {
                String startDate = module.getStart_date() != null
                        ? new java.text.SimpleDateFormat("dd/MM/yyyy").format(module.getStart_date())
                        : "N/A";
                String endDate = module.getEnd_date() != null
                        ? new java.text.SimpleDateFormat("dd/MM/yyyy").format(module.getEnd_date())
                        : "N/A";

                addTableRow(moduleTable, new String[] {
                        module.getId(),
                        module.getName(),
                        startDate,
                        endDate,
                        module.getResponsable()
                });
            }

            document.add(moduleTable);
        } else {
            Paragraph noModules = new Paragraph("Aucun module trouvé pour ce projet.",
                    FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 11, BaseColor.GRAY));
            noModules.setAlignment(Element.ALIGN_CENTER);
            document.add(noModules);
        }
    }

    private void addDetailedModuleSections(Document document, List<ModulesReDto> modules,
            List<SousModulesResDto> allSousModules) throws DocumentException {
        if (modules != null && !modules.isEmpty()) {
            for (ModulesReDto module : modules) {
                addNewPage(document);

                // Module header
                Paragraph moduleTitle = new Paragraph("MODULE DÉTAILLÉ: " + module.getName(), moduleFont);
                moduleTitle.setSpacingBefore(20);
                moduleTitle.setSpacingAfter(15);
                document.add(moduleTitle);

                // Module details
                PdfPTable moduleDetailTable = createStyledTable(2, new float[] { 1, 2 });
                addTableRow(moduleDetailTable, "ID Module:", module.getId(), boldFont, normalFont);
                addTableRow(moduleDetailTable, "Nom:", module.getName(), boldFont, normalFont);
                addTableRow(moduleDetailTable, "Description:",
                        module.getDescription() != null ? module.getDescription() : "Aucune description",
                        boldFont, normalFont);
                addTableRow(moduleDetailTable, "Responsable:", module.getResponsable(), boldFont, normalFont);
                addTableRow(moduleDetailTable, "Projet:", module.getProject_name(), boldFont, normalFont);

                document.add(moduleDetailTable);

                // Sub-modules for this module
                addSubModulesForModule(document, module.getId(), allSousModules);
            }
        }
    }

    private void addSubModulesForModule(Document document, String moduleId,
            List<SousModulesResDto> allSousModules) throws DocumentException {
        Paragraph subModuleTitle = new Paragraph("Sous-Modules:", subHeaderFont);
        subModuleTitle.setSpacingBefore(20);
        subModuleTitle.setSpacingAfter(10);
        document.add(subModuleTitle);

        // Filter sub-modules for this module (assuming relationship through naming or
        // other logic)
        if (allSousModules != null && !allSousModules.isEmpty()) {
            PdfPTable subModuleTable = createStyledTable(5, new float[] { 1f, 2f, 2f, 1.5f, 1f });
            subModuleTable.setSpacingBefore(10);

            addTableHeaderRow(subModuleTable, new String[] {
                    "ID", "Nom", "Description", "Dates", "Actif"
            });

            for (SousModulesResDto sousModule : allSousModules) {
                String startDate = sousModule.getStart_date() != null
                        ? new java.text.SimpleDateFormat("dd/MM/yyyy").format(sousModule.getStart_date())
                        : "N/A";
                String endDate = sousModule.getEnd_date() != null
                        ? new java.text.SimpleDateFormat("dd/MM/yyyy").format(sousModule.getEnd_date())
                        : "N/A";
                String dates = startDate + " - " + endDate;

                BaseColor rowColor = Boolean.TRUE.equals(sousModule.getActive()) ? new BaseColor(235, 255, 235)
                        : new BaseColor(255, 235, 235);

                addTableRowWithColor(subModuleTable, new String[] {
                        sousModule.getId(),
                        sousModule.getName(),
                        sousModule.getDescription() != null ? sousModule.getDescription() : "N/A",
                        dates,
                        Boolean.TRUE.equals(sousModule.getActive()) ? "Oui" : "Non"
                }, rowColor);
            }

            document.add(subModuleTable);
        } else {
            Paragraph noSubModules = new Paragraph("Aucun sous-module trouvé pour ce module.",
                    FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 10, BaseColor.GRAY));
            noSubModules.setAlignment(Element.ALIGN_CENTER);
            noSubModules.setSpacingBefore(10);
            document.add(noSubModules);
        }
    }

    private void addMeetingsSection(Document document, List<RenionResDto> renions) throws DocumentException {
        addNewPage(document);

        Paragraph meetingsTitle = new Paragraph("4. RÉUNIONS INCLUSES", headerFont);
        meetingsTitle.setSpacingBefore(20);
        meetingsTitle.setSpacingAfter(15);
        document.add(meetingsTitle);

        if (renions != null && !renions.isEmpty()) {
            PdfPTable meetingTable = createStyledTable(4, new float[] { 1f, 2.5f, 1.5f, 1f });
            meetingTable.setSpacingBefore(10);

            addTableHeaderRow(meetingTable, new String[] {
                    "ID", "Titre", "Date", "Type"
            });

            for (RenionResDto renion : renions) {
                String dateStr = renion.getDate() != null
                        ? new java.text.SimpleDateFormat("dd/MM/yyyy").format(renion.getDate())
                        : "N/A";
                String typeStr = renion.getType() != null ? renion.getType().toString() : "N/A";

                addTableRow(meetingTable, new String[] {
                        renion.getId(),
                        renion.getTitre(),
                        dateStr,
                        typeStr
                });
            }

            document.add(meetingTable);
        } else {
            Paragraph noMeetings = new Paragraph("Aucune réunion trouvée pour ce projet.",
                    FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 11, BaseColor.GRAY));
            noMeetings.setAlignment(Element.ALIGN_CENTER);
            document.add(noMeetings);
        }
    }

    // Utility methods
    private void addNewPage(Document document) throws DocumentException {
        document.newPage();
    }

    private void addSeparationLine(Document document) throws DocumentException {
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

    private PdfPTable createStyledTable(int columns, float[] widths) throws DocumentException {
        PdfPTable table = new PdfPTable(columns);
        table.setWidthPercentage(100);
        if (widths != null) {
            table.setWidths(widths);
        }
        table.setSpacingBefore(10);
        table.setSpacingAfter(10);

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
            PdfPCell cell = new PdfPCell(new Phrase(header, boldFont));
            cell.setBackgroundColor(new BaseColor(220, 220, 220));
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            cell.setPadding(8);
            cell.setBorderWidth(0.5f);
            cell.setBorderColor(BaseColor.BLACK);
            table.addCell(cell);
        }
    }

    private void addTableRow(PdfPTable table, String[] values) {
        for (String value : values) {
            PdfPCell cell = new PdfPCell(new Phrase(value, smallFont));
            cell.setPadding(6);
            cell.setBorderWidth(0.5f);
            cell.setBorderColor(BaseColor.BLACK);
            table.addCell(cell);
        }
    }

    private void addTableRowWithColor(PdfPTable table, String[] values, BaseColor backgroundColor) {
        for (String value : values) {
            PdfPCell cell = new PdfPCell(new Phrase(value, smallFont));
            cell.setBackgroundColor(backgroundColor);
            cell.setPadding(6);
            cell.setBorderWidth(0.5f);
            cell.setBorderColor(BaseColor.BLACK);
            table.addCell(cell);
        }
    }

    private void addCompanyLogo(PdfPCell logoCell) {
        try {
            // Try to load logo from classpath
            ClassPathResource logoResource = new ClassPathResource("static/images/company-logo.png");
            if (logoResource.exists()) {
                try (InputStream logoStream = logoResource.getInputStream()) {
                    byte[] logoBytes = logoStream.readAllBytes();
                    Image logo = Image.getInstance(logoBytes);
                    logo.scaleToFit(80, 60);
                    logoCell.addElement(new Chunk(logo, 0, 0));
                    return;
                }
            }
        } catch (Exception e) {
            log.warn("Could not load company logo, using placeholder: {}", e.getMessage());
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

    /**
     * Generate professional filename for the report
     */
    public String generateFilename(String renionId, ProjectResDto project) {
        java.text.SimpleDateFormat dateFormatter = new java.text.SimpleDateFormat("yyyyMMdd");
        String formattedDate = dateFormatter.format(new java.util.Date());

        String cleanProjectName = project.getName()
                .replaceAll("[^a-zA-Z0-9\s]", "")
                .replaceAll("\s+", "_")
                .substring(0, Math.min(20, project.getName().replaceAll("[^a-zA-Z0-9\s]", "").length()));

        return String.format("Rapport_Reunion_%s_%s_%s.pdf", cleanProjectName, renionId, formattedDate);
    }

    /**
     * Header and Footer Event Handler
     */
    class HeaderFooterPageEvent extends PdfPageEventHelper {
        private Map<String, Object> summaryData;

        public HeaderFooterPageEvent(Map<String, Object> data) {
            this.summaryData = data;
        }

        @Override
        public void onEndPage(PdfWriter writer, Document document) {
            addConsistentHeader(writer, document);
            addConsistentFooter(writer, document);
        }

        private void addConsistentHeader(PdfWriter writer, Document document) {
            PdfContentByte cb = writer.getDirectContent();

            float headerY = PageSize.A4.getHeight() - 42.5f;

            // Header background
            cb.setColorFill(new BaseColor(248, 249, 250));
            cb.rectangle(document.left() - 10, headerY - 25, document.right() - document.left() + 20, 35);
            cb.fill();

            // Header line
            cb.setLineWidth(3f);
            cb.setColorStroke(PRIMARY_COLOR);
            cb.moveTo(document.left(), headerY - 5);
            cb.lineTo(document.right(), headerY - 5);
            cb.stroke();

            // Company name
            ColumnText.showTextAligned(cb, Element.ALIGN_LEFT,
                    new Phrase(COMPANY_NAME, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, PRIMARY_COLOR)),
                    document.left(), headerY + 10, 0);

            ColumnText.showTextAligned(cb, Element.ALIGN_LEFT,
                    new Phrase("Rapport de Réunion - Gestion de Projets",
                            FontFactory.getFont(FontFactory.HELVETICA, 8, SECONDARY_COLOR)),
                    document.left(), headerY - 2, 0);

            // Confidentiality notice
            ColumnText.showTextAligned(cb, Element.ALIGN_RIGHT,
                    new Phrase("CONFIDENTIEL", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8, ACCENT_COLOR)),
                    document.right(), headerY + 5, 0);
        }

        private void addConsistentFooter(PdfWriter writer, Document document) {
            PdfContentByte cb = writer.getDirectContent();

            float footerY = 42.5f;

            // Footer background
            cb.setColorFill(new BaseColor(248, 249, 250));
            cb.rectangle(document.left() - 10, footerY - 5, document.right() - document.left() + 20, 50);
            cb.fill();

            // Footer line
            cb.setLineWidth(2f);
            cb.setColorStroke(PRIMARY_COLOR);
            cb.moveTo(document.left(), footerY + 40);
            cb.lineTo(document.right(), footerY + 40);
            cb.stroke();

            // Company information
            ColumnText.showTextAligned(cb, Element.ALIGN_LEFT,
                    new Phrase(COMPANY_NAME + " - " + COMPANY_ADDRESS,
                            FontFactory.getFont(FontFactory.HELVETICA, 8, SECONDARY_COLOR)),
                    document.left(), footerY + 25, 0);

            ColumnText.showTextAligned(cb, Element.ALIGN_LEFT,
                    new Phrase("Tél: " + COMPANY_PHONE + " | Email: " + COMPANY_EMAIL + " | Web: " + COMPANY_WEBSITE,
                            FontFactory.getFont(FontFactory.HELVETICA, 8, SECONDARY_COLOR)),
                    document.left(), footerY + 15, 0);

            // Page numbering
            ColumnText.showTextAligned(cb, Element.ALIGN_RIGHT,
                    new Phrase("Page " + writer.getPageNumber(),
                            FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, PRIMARY_COLOR)),
                    document.right(), footerY + 25, 0);

            // Document date
            java.text.SimpleDateFormat dtFormatter = new java.text.SimpleDateFormat("dd/MM/yyyy");
            ColumnText.showTextAligned(cb, Element.ALIGN_RIGHT,
                    new Phrase("Généré le: " + dtFormatter.format(new java.util.Date()),
                            FontFactory.getFont(FontFactory.HELVETICA, 7, BaseColor.GRAY)),
                    document.right(), footerY + 15, 0);
        }
    }
}