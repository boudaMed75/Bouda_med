package bouda.med.company.models;

import java.time.LocalTime;

import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnore;

import bouda.med.company.annotation.encryption.EncryptedField;
import bouda.med.company.models.audit.AuditableEntity;
import bouda.med.company.models.listeners.EncryptionEntityListener;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@EntityListeners(EncryptionEntityListener.class)
@EqualsAndHashCode(callSuper = true, exclude = { "projetRenion", "objectifs", "demandeEns", "participants" })
@ToString(exclude = { "projetRenion", "objectifs", "demandeEns", "participants" })
public class Renion extends AuditableEntity {

    public enum TypeReunion {
        MENSUELLE,
        LANCEMENT_PROJET,
        FIN_PROJET,
        URGENT_CHEF_PROJET,
        DEMANDE_ENCADRANT,
        RENION_EVALUATION
    }

    public enum StatutReunion {
        PLANIFIEE, // Par défaut
        TERMINEE, // Réunion effectuée
        REPORTEE, // Réunion décalée
        ANNULEE // Réunion annulée
    }

    @Id
    private String id;

    @Column(name = "date", nullable = false)
    @EncryptedField
    private java.time.LocalDate date;

    /**
     * Helper to get the full date and time of the meeting
     */
    public java.time.LocalDateTime getStartDateTime() {
        if (date == null || getDateHeure() == null) {
            return null;
        }
        return java.time.LocalDateTime.of(date, getDateHeure());
    }

    @EncryptedField
    private String titre;

    @Enumerated(EnumType.STRING)
    @EncryptedField
    private TypeReunion type;

    @Enumerated(EnumType.STRING)
    @EncryptedField
    private StatutReunion statut;

    @Column(name = "heure", nullable = false)
    @EncryptedField
    private LocalTime dateHeure;

    @Column(name = "lieu", length = 200)
    @EncryptedField
    private String lieu;

    // Pour les réunions reportées
    @EncryptedField
    private Date nouvelleDate;

    @EncryptedField
    private LocalTime nouvelleHeure;

    @EncryptedField
    private String motifReport;

    // Pour suivre si le compte-rendu a été fait
    @EncryptedField
    private boolean compteRenduFait;

    // Durée de la réunion en heures (par défaut 2h)
    @EncryptedField
    private Integer duree = 2;

    public Integer getDuree() {
        return duree != null ? duree : 2;
    }



    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "projet_id")
    private Projet projetRenion;

    @OneToMany(mappedBy = "objRenion", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<Objectif> objectifs;

    @OneToMany(mappedBy = "demandeRenion", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<DemandeEn> demandeEns;

    // Participants - Many-to-Many relationship with User through Participant
    @OneToMany(mappedBy = "renion", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Participant> participants;

    @PrePersist
    public void generateId() {
        this.id = UUID.randomUUID().toString();
        this.statut = StatutReunion.PLANIFIEE; // Statut par défaut
    }

    // Méthodes utilitaires
    public void marquerCommeTerminee() {
        this.statut = StatutReunion.TERMINEE;
        this.compteRenduFait = true;
    }

    public void reporter(Date nouvelleDate, LocalTime nouvelleHeure, String motif) {
        this.statut = StatutReunion.REPORTEE;
        this.nouvelleDate = nouvelleDate;
        this.nouvelleHeure = nouvelleHeure;
        this.motifReport = motif;
    }

    public void annuler(String motif) {
        this.statut = StatutReunion.ANNULEE;
        this.motifReport = motif;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        if (!super.equals(o))
            return false;
        Renion renion = (Renion) o;
        return compteRenduFait == renion.compteRenduFait &&
                Objects.equals(id, renion.id) &&
                Objects.equals(date, renion.date) &&
                Objects.equals(titre, renion.titre) &&
                type == renion.type &&
                statut == renion.statut &&
                Objects.equals(dateHeure, renion.dateHeure) &&
                Objects.equals(lieu, renion.lieu) &&
                Objects.equals(nouvelleDate, renion.nouvelleDate) &&
                Objects.equals(nouvelleHeure, renion.nouvelleHeure) &&
                Objects.equals(motifReport, renion.motifReport) &&
                Objects.equals(duree, renion.duree);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), id, date, titre, type, statut, dateHeure, lieu,
                nouvelleDate, nouvelleHeure, motifReport, compteRenduFait, duree);
    }
}