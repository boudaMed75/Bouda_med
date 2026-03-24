package bouda.med.company.models;

import java.util.Date;
import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnore;

import bouda.med.company.exception.ValidationException;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.validation.constraints.AssertTrue;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
public class SousModules {

    @Id
    private String id;

    private String name;
    private String description;
    private Date start_date;
    private Date end_date;
    private Boolean active;
    private Double note_sous_module;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "module_id")
    private Modules module;

    @OneToMany(mappedBy = "sousModules", cascade = CascadeType.ALL)
    private List<Chapitre> chapitres;

    // Méthode unique @PrePersist
    @PrePersist
    public void prePersistOperations() {
        // Générer l'ID si nécessaire
        if (this.id == null) {
            this.id = UUID.randomUUID().toString();
        }
        
        // Valider les dates par rapport au module parent
        validateDates();
    }

    // Validation avant la mise à jour
    @PreUpdate
    public void validateDates() {
        if (module != null && module.getProjet() != null) {
            if (start_date.before(module.getProjet().getStart_date())) {
                throw new ValidationException("La date de début du sous-module ne peut pas être antérieure à celle du projet");
            }
            
            if (end_date.after(module.getProjet().getEnd_date())) {
                throw new ValidationException("La date de fin du sous-module ne peut pas dépasser celle du projet");
            }
            
            if (start_date.after(end_date)) {
                throw new ValidationException("La date de début ne peut pas être postérieure à la date de fin");
            }
            
            // Validation supplémentaire: les dates du sous-module doivent être dans l'intervalle du module parent
            if (start_date.before(module.getStart_date())) {
                throw new ValidationException("La date de début du sous-module ne peut pas être antérieure à celle du module");
            }
            
            if (end_date.after(module.getEnd_date())) {
                throw new ValidationException("La date de fin du sous-module ne peut pas dépasser celle du module");
            }
        }
    }

    // Méthode de validation pour les annotations @Valid
    @AssertTrue(message = "Les dates du sous-module doivent être comprises dans les dates du module et du projet")
    public boolean isDatesWithinModuleAndProjectRange() {
        if (module == null || start_date == null || end_date == null) {
            return true; // La validation passe si les données nécessaires ne sont pas disponibles
        }
        
        boolean withinProject = true;
        if (module.getProjet() != null) {
            withinProject = !start_date.before(module.getProjet().getStart_date()) && 
                           !end_date.after(module.getProjet().getEnd_date());
        }
        
        boolean withinModule = !start_date.before(module.getStart_date()) && 
                              !end_date.after(module.getEnd_date()) &&
                              !start_date.after(end_date);
        
        return withinProject && withinModule;
    }

    // Méthode utilitaire pour vérifier si le sous-module est actif en fonction des dates
    public boolean isCurrentlyActive() {
        if (active == null || !active) {
            return false;
        }
        
        Date now = new Date();
        return now.after(start_date) && now.before(end_date);
    }

    // Méthode pour calculer la durée du sous-module en jours
    public long getDurationInDays() {
        if (start_date == null || end_date == null) {
            return 0;
        }
        
        long diff = end_date.getTime() - start_date.getTime();
        return diff / (1000 * 60 * 60 * 24); // Conversion en jours
    }
}