package bouda.med.company.models;

import java.util.Date;
import java.util.UUID;

import bouda.med.company.user.User;
import bouda.med.company.models.audit.AuditableEntity;
import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "participant")
public class Participant extends AuditableEntity {

    public enum StatutInvitation {
        INVITE, // Invité
        ACCEPTE, // Accepté
        DECLINE, // Décliné
        EN_ATTENTE // En attente de réponse
    }

    public enum RoleParticipant {
        ORGANISATEUR, // Organisateur/Chef de projet
        ENCADRANT, // Encadrant/Superviseur
        INVITE, // Invité
        OBSERVATEUR // Observateur
    }

    @Id
    private String id;

    // Relations - Many-to-Many bridge between User and Renion
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnore
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "renion_id", nullable = false)
    @JsonIgnore
    private Renion renion;

    // Informations de participation
    @Enumerated(EnumType.STRING)
    @Column(name = "statut_invitation", length = 20)
    private StatutInvitation statutInvitation = StatutInvitation.EN_ATTENTE;

    @Enumerated(EnumType.STRING)
    @Column(name = "role_participant", length = 20)
    private RoleParticipant roleParticipant = RoleParticipant.INVITE;

    // Suivi de présence
    private Boolean present = false;
    private Date heureArrivee;
    private Date heureSortie;
    private String commentaire;

    // Métadonnées d'invitation
    private Date dateInvitation;
    private Date dateReponse;
    private String motifDeclin; // Si décliné
    private Boolean status = true;

    @PrePersist
    public void generateId() {
        if (this.id == null) {
            this.id = UUID.randomUUID().toString();
        }
        if (this.dateInvitation == null) {
            this.dateInvitation = new Date();
        }
    }

    // Méthodes utilitaires
    public void accepterInvitation() {
        this.statutInvitation = StatutInvitation.ACCEPTE;
        this.dateReponse = new Date();
    }

    public void declinerInvitation(String motif) {
        this.statutInvitation = StatutInvitation.DECLINE;
        this.dateReponse = new Date();
        this.motifDeclin = motif;
    }

    public void marquerPresence() {
        this.present = true;
        this.heureArrivee = new Date();
    }

    public void marquerSortie() {
        this.heureSortie = new Date();
    }

}
