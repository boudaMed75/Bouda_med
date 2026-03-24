package bouda.med.company.models;

import java.util.Date;
import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnore;

import bouda.med.company.exception.ValidationException;
import bouda.med.company.models.audit.AuditableEntity;
import bouda.med.company.user.User;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.validation.constraints.AssertTrue;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
public class Modules {

    @Id
    private String id;
    private String name;
    private String description;
    private Date start_date;
    private Date end_date;
    private Boolean is_active;
    private Double note_mo;
    private String code_module;
    private String type;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User encadrant;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "project_id")
    private Projet projet;

    @OneToMany(mappedBy = "module", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<SousModules> sousModules;

    @OneToMany(mappedBy = "demandedModel", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<DemandeEn> demandeEns;

    // Méthode unique @PrePersist qui combine les deux fonctionnalités
    @PrePersist
    public void prePersistOperations() {
        // Générer l'ID si nécessaire
        if (this.id == null) {
            this.id = UUID.randomUUID().toString();
        }
        
        // Valider les dates
        validateDates();
    }

    // Validation avant la mise à jour
    @PreUpdate
    public void validateDates() {
        if (projet != null) {
            if (start_date.before(projet.getStart_date())) {
                throw new ValidationException("La date de début du module ne peut pas être antérieure à celle du projet");
            }
            
            if (end_date.after(projet.getEnd_date())) {
                throw new ValidationException("La date de fin du module ne peut pas dépasser celle du projet");
            }
            
            if (start_date.after(end_date)) {
                throw new ValidationException("La date de début ne peut pas être postérieure à la date de fin");
            }
        }
    }

    // Méthode de validation pour les annotations @Valid
    @AssertTrue(message = "Les dates du module doivent être comprises dans les dates du projet")
    public boolean isDatesWithinProjectRange() {
        if (projet == null || start_date == null || end_date == null) {
            return true; // La validation passe si les données nécessaires ne sont pas disponibles
        }
        
        return !start_date.before(projet.getStart_date()) && 
               !end_date.after(projet.getEnd_date()) &&
               !start_date.after(end_date);
    }

    // Méthode utilitaire pour vérifier si le module est actif en fonction des dates
    public boolean isCurrentlyActive() {
        if (is_active == null || !is_active) {
            return false;
        }
        
        Date now = new Date();
        return now.after(start_date) && now.before(end_date);
    }

    // Méthode pour calculer la durée du module en jours
    public long getDurationInDays() {
        if (start_date == null || end_date == null) {
            return 0;
        }
        
        long diff = end_date.getTime() - start_date.getTime();
        return diff / (1000 * 60 * 60 * 24); // Conversion en jours
    }
}