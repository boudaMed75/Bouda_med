package bouda.med.company.models;

import java.time.LocalTime;
import java.util.Date;
import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnore;

import bouda.med.company.annotation.encryption.EncryptedField;
import bouda.med.company.models.audit.AuditableEntity;
import bouda.med.company.models.listeners.EncryptionEntityListener;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Entity
@EntityListeners(EncryptionEntityListener.class)
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = true, exclude = {"emploiDuTemps", "module", "suivis"})
@ToString(exclude = {"emploiDuTemps", "module", "suivis"})
public class Seance extends AuditableEntity {
    
    public enum JourSemaine {
        LUNDI, MARDI, MERCREDI, JEUDI, VENDREDI, SAMEDI, DIMANCHE
    }
    
    public enum StatusSeance {
        PLANIFIEE,     // Séance programmée
        EN_COURS,      // Séance en cours
        TERMINEE,      // Séance terminée
        ANNULEE,       // Séance annulée
        REPORTEE       // Séance reportée
    }
    
    public enum TypeSeance {
        COURS,         // Séance de cours théorique
        TP             // Travaux pratiques
    }
    
    @Id
    private String id;
    
    @Column(name = "heure_debut", nullable = false)
    @EncryptedField
    private LocalTime heureDebut;

    @Column(name = "heure_debut_encrypted")
    private String heureDebut_encrypted;
    
    @Column(name = "heure_fin", nullable = false)
    @EncryptedField
    private LocalTime heureFin;

    @Column(name = "heure_fin_encrypted")
    private String heureFin_encrypted;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "jour_semaine", nullable = false)
    @EncryptedField
    private JourSemaine jourSemaine;

    @Column(name = "jour_semaine_encrypted")
    private String jourSemaine_encrypted;
    
    @Column(name = "date_seance")
    @EncryptedField
    private Date dateSeance;

    @Column(name = "date_seance_encrypted")
    private String dateSeance_encrypted;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status_seance", nullable = false)
    @EncryptedField
    private StatusSeance statusSeance = StatusSeance.PLANIFIEE;

    @Column(name = "status_seance_encrypted")
    private String statusSeance_encrypted;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "type_seance")
    @EncryptedField
    private TypeSeance typeSeance;

    @Column(name = "type_seance_encrypted")
    private String typeSeance_encrypted;
    
    @Column(name = "salle", length = 100)
    @EncryptedField
    private String salle;
    
    @Column(name = "notes", length = 1000)
    @EncryptedField
    private String notes;
    
    @Column(name = "duree_minutes")
    @EncryptedField
    private Integer dureeMinutes;

    @Column(name = "duree_minutes_encrypted")
    private String dureeMinutes_encrypted;
    
    // Relation avec l'emploi du temps
    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "emploi_du_temps_id")
    private EmploiDuTemps emploiDuTemps;
    
    // Relation avec le module assigné à cette séance
    @ManyToOne
    @JoinColumn(name = "module_id")
    private Modules module;
    
    // Relation avec les suivis de cette séance
    @JsonIgnore
    @OneToMany(mappedBy = "seancePlanifiee", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<SuiviSeance> suivis;
    
    @PrePersist
    public void generateId() {
        if (this.id == null) {
            this.id = UUID.randomUUID().toString();
        }
        
        // Calculer automatiquement la durée si non définie
        if (this.dureeMinutes == null && this.heureDebut != null && this.heureFin != null) {
            this.dureeMinutes = (int) java.time.Duration.between(heureDebut, heureFin).toMinutes();
        }
    }
    
    /**
     * Vérifie si la séance est actuellement en cours
     */
    public boolean estEnCours() {
        if (dateSeance == null || heureDebut == null || heureFin == null) {
            return false;
        }
        
        Date maintenant = new Date();
        LocalTime heureMaintenant = LocalTime.now();
        
        // Vérifier si c'est le bon jour et la bonne heure
        boolean bonneDate = isSameDay(maintenant, dateSeance);
        boolean bonneHeure = !heureMaintenant.isBefore(heureDebut) && !heureMaintenant.isAfter(heureFin);
        
        return bonneDate && bonneHeure && statusSeance == StatusSeance.EN_COURS;
    }
    
    /**
     * Vérifie si la séance est programmée pour aujourd'hui
     */
    public boolean estAujourdhui() {
        if (dateSeance == null) {
            return false;
        }
        return isSameDay(new Date(), dateSeance);
    }
    
    /**
     * Démarre la séance
     */
    public void demarrer() {
        this.statusSeance = StatusSeance.EN_COURS;
    }
    
    /**
     * Termine la séance
     */
    public void terminer() {
        this.statusSeance = StatusSeance.TERMINEE;
    }
    
    /**
     * Annule la séance
     */
    public void annuler(String raison) {
        this.statusSeance = StatusSeance.ANNULEE;
        this.notes = (this.notes != null ? this.notes + " | " : "") + "ANNULÉE: " + raison;
    }
    
    /**
     * Reporte la séance
     */
    public void reporter(Date nouvelleDate, String raison) {
        this.statusSeance = StatusSeance.REPORTEE;
        this.notes = (this.notes != null ? this.notes + " | " : "") + "REPORTÉE: " + raison;
        // Note: la nouvelle date pourrait être gérée avec une entité séparée ou un champ additionnel
    }
    
    /**
     * Retourne la durée de la séance en heures
     */
    public double getDureeEnHeures() {
        return dureeMinutes != null ? dureeMinutes / 60.0 : 0.0;
    }
    
    /**
     * Vérifie si deux dates sont le même jour
     */
    private boolean isSameDay(Date date1, Date date2) {
        java.util.Calendar cal1 = java.util.Calendar.getInstance();
        java.util.Calendar cal2 = java.util.Calendar.getInstance();
        cal1.setTime(date1);
        cal2.setTime(date2);
        
        return cal1.get(java.util.Calendar.YEAR) == cal2.get(java.util.Calendar.YEAR) &&
               cal1.get(java.util.Calendar.DAY_OF_YEAR) == cal2.get(java.util.Calendar.DAY_OF_YEAR);
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        Seance seance = (Seance) o;
        return Objects.equals(id, seance.id) &&
                Objects.equals(heureDebut, seance.heureDebut) &&
                Objects.equals(heureFin, seance.heureFin) &&
                jourSemaine == seance.jourSemaine &&
                Objects.equals(dateSeance, seance.dateSeance) &&
                statusSeance == seance.statusSeance &&
                Objects.equals(salle, seance.salle) &&
                Objects.equals(notes, seance.notes) &&
                Objects.equals(dureeMinutes, seance.dureeMinutes);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), id, heureDebut, heureFin, jourSemaine, 
                dateSeance, statusSeance, salle, notes, dureeMinutes);
    }
}