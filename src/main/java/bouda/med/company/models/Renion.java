package bouda.med.company.models;

import java.time.LocalTime;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity

public class Renion {

    public enum TypeReunion {
        MENSUELLE,
        LANCEMENT_PROJET,
        FIN_PROJET,
        URGENT_CHEF_PROJET,
        DEMANDE_ENCADRANT
    }

    public enum StatutReunion {
        PLANIFIEE,    // Par défaut
        TERMINEE,     // Réunion effectuée
        REPORTEE,     // Réunion décalée
        ANNULEE       // Réunion annulée
    }

    @Id
    private String id;

    private Date date;
    private String titre;

    @Enumerated(EnumType.STRING)
    private TypeReunion type;

    @Enumerated(EnumType.STRING)
    private StatutReunion statut;

    @Column(name = "heure", nullable = false)
    private LocalTime dateHeure;

    @Column(name = "lieu", length = 200)
    private String lieu;

    // Pour les réunions reportées
    private Date nouvelleDate; 
    private LocalTime nouvelleHeure;
    private String motifReport;

    // Pour suivre si le compte-rendu a été fait
    private boolean compteRenduFait;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "projet_id")
    private Projet projetRenion;

    @OneToMany(mappedBy = "objRenion", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<Objectif> objectifs;

    @OneToMany(mappedBy = "demandeRenion", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<DemandeEn> demandeEns;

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
    
}