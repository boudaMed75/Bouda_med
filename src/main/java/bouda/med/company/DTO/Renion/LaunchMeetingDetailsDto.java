package bouda.med.company.DTO.Renion;

import java.time.LocalTime;
import java.util.Date;
import java.util.List;

import bouda.med.company.models.Renion;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO spécialisé pour les réunions de lancement de projet
 * Permet de remplir les données vides créées automatiquement
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LaunchMeetingDetailsDto {

    private String reunionId;
    private String projectId;
    private String projectName;

    // Informations de base de la réunion
    private String titre;
    private Date date;
    private LocalTime heure;
    private String lieu;

    // Informations spécifiques au lancement
    private String objectifPrincipal;
    private String presentationEquipe;
    private String planningGeneral;
    private String ressourcesNecessaires;
    private String risquesIdentifies;
    private String prochainerEtapes;

    // Participants
    private List<String> participantsRequis;
    private List<String> participantsOptionels;

    // Ordre du jour
    private List<String> ordreJour;

    // Documents à préparer
    private List<String> documentsAPrevoir;

    // Statut de remplissage
    private Boolean estRemplie;
    private Boolean presentationPrete;
    private Boolean lieuConfirme;
    private Boolean participantsInvites;

    // Commentaires
    private String commentaires;
    private String instructionsSpeciales;

    /**
     * Crée un DTO à partir d'une entité Renion de lancement
     */
    public static LaunchMeetingDetailsDto fromRenion(Renion renion) {
        if (renion == null || renion.getType() != Renion.TypeReunion.LANCEMENT_PROJET) {
            return null;
        }

        return LaunchMeetingDetailsDto.builder()
                .reunionId(renion.getId())
                .projectId(renion.getProjetRenion() != null ? renion.getProjetRenion().getProjectID() : null)
                .projectName(renion.getProjetRenion() != null ? renion.getProjetRenion().getName() : null)
                .titre(renion.getTitre())
                .date(java.sql.Date.valueOf(renion.getDate()))
                .heure(renion.getDateHeure())
                .lieu(renion.getLieu())
                .estRemplie(isRenionRemplie(renion))
                .presentationPrete(false) // À remplir par l'utilisateur
                .lieuConfirme(renion.getLieu() != null && !renion.getLieu().equals("À définir"))
                .participantsInvites(false) // À remplir par l'utilisateur
                .build();
    }

    /**
     * Vérifie si une réunion de lancement est complètement remplie
     */
    private static boolean isRenionRemplie(Renion renion) {
        return renion.getLieu() != null &&
                !renion.getLieu().equals("À définir") &&
                renion.getDate() != null &&
                renion.getDateHeure() != null;
    }

    /**
     * Crée un template par défaut pour une réunion de lancement
     */
    public static LaunchMeetingDetailsDto createDefaultTemplate(String projectId, String projectName) {
        return LaunchMeetingDetailsDto.builder()
                .projectId(projectId)
                .projectName(projectName)
                .titre("Réunion de Lancement - " + projectName)
                .objectifPrincipal("Lancer officiellement le projet " + projectName)
                .ordreJour(List.of(
                        "1. Présentation du projet et objectifs",
                        "2. Présentation de l'équipe et rôles",
                        "3. Planning général et jalons",
                        "4. Ressources et budget",
                        "5. Gestion des risques",
                        "6. Communication et reporting",
                        "7. Questions et discussions",
                        "8. Prochaines étapes"))
                .documentsAPrevoir(List.of(
                        "Cahier des charges du projet",
                        "Planning détaillé",
                        "Organigramme de l'équipe",
                        "Budget prévisionnel",
                        "Plan de gestion des risques"))
                .participantsRequis(List.of(
                        "Chef de projet",
                        "Équipe principale",
                        "Sponsors du projet"))
                .estRemplie(false)
                .presentationPrete(false)
                .lieuConfirme(false)
                .participantsInvites(false)
                .instructionsSpeciales("Réunion de lancement automatiquement générée. Veuillez compléter les détails.")
                .build();
    }

    /**
     * Calcule le pourcentage de completion de la réunion
     */
    public int getCompletionPercentage() {
        int totalFields = 10; // Nombre total de champs importants
        int completedFields = 0;

        if (titre != null && !titre.isEmpty())
            completedFields++;
        if (date != null)
            completedFields++;
        if (heure != null)
            completedFields++;
        if (lieu != null && !lieu.equals("À définir"))
            completedFields++;
        if (objectifPrincipal != null && !objectifPrincipal.isEmpty())
            completedFields++;
        if (ordreJour != null && !ordreJour.isEmpty())
            completedFields++;
        if (participantsRequis != null && !participantsRequis.isEmpty())
            completedFields++;
        if (Boolean.TRUE.equals(presentationPrete))
            completedFields++;
        if (Boolean.TRUE.equals(lieuConfirme))
            completedFields++;
        if (Boolean.TRUE.equals(participantsInvites))
            completedFields++;

        return (completedFields * 100) / totalFields;
    }

    /**
     * Vérifie si la réunion est prête à être organisée
     */
    public boolean isReadyToConduct() {
        return Boolean.TRUE.equals(estRemplie) &&
                Boolean.TRUE.equals(presentationPrete) &&
                Boolean.TRUE.equals(lieuConfirme) &&
                Boolean.TRUE.equals(participantsInvites) &&
                date != null &&
                heure != null &&
                lieu != null && !lieu.equals("À définir");
    }

    /**
     * Obtient la liste des éléments manquants
     */
    public List<String> getMissingElements() {
        List<String> missing = new java.util.ArrayList<>();

        if (lieu == null || lieu.equals("À définir")) {
            missing.add("Lieu de la réunion");
        }
        if (objectifPrincipal == null || objectifPrincipal.isEmpty()) {
            missing.add("Objectif principal");
        }
        if (ordreJour == null || ordreJour.isEmpty()) {
            missing.add("Ordre du jour");
        }
        if (participantsRequis == null || participantsRequis.isEmpty()) {
            missing.add("Liste des participants requis");
        }
        if (!Boolean.TRUE.equals(presentationPrete)) {
            missing.add("Préparation de la présentation");
        }
        if (!Boolean.TRUE.equals(participantsInvites)) {
            missing.add("Invitation des participants");
        }

        return missing;
    }
}