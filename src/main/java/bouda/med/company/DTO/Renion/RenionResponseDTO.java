package bouda.med.company.DTO.Renion;

import bouda.med.company.models.Renion.TypeReunion;
import bouda.med.company.models.Renion.StatutReunion;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalTime;
import java.util.Date;

/**
 * DTO de réponse pour les opérations de plateforme de réunion.
 * Contient toutes les informations nécessaires pour les fonctionnalités de réunion.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RenionResponseDTO {
    
    private String id;
    private String titre;
    private Date date;
    private LocalTime heure;
    private String lieu;
    private TypeReunion type;
    private StatutReunion statut;
    private Integer duree; // Durée en heures
    
    // Informations sur le projet
    private String projetId;
    private String projetNom;
    
    // Informations additionnelles pour la plateforme de réunion
    private String description;
    private Integer maxParticipants;
    private Integer currentParticipants;
    
    // Métadonnées
    private Date dateCreation;
    private Date dateModification;
    
    // Statuts pour l'interface utilisateur
    private boolean canJoin;
    private boolean isActive;
    private boolean isUpcoming;
    private boolean hasEnded;
    
    // Informations de connexion (si applicable)
    private String meetingUrl;
    private String accessCode;
    private String dialInNumber;
}