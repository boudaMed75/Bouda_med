package bouda.med.company.models;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnore;

import bouda.med.company.annotation.encryption.EncryptedField;
import bouda.med.company.exception.ValidationException;
import bouda.med.company.models.audit.AuditableEntity;
import bouda.med.company.models.listeners.EncryptionEntityListener;
import bouda.med.company.user.User;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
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
@EqualsAndHashCode(callSuper = true, exclude = {"encadrant", "projet", "sousModules", "demandeEns"})
@ToString(exclude = {"encadrant", "projet", "sousModules", "demandeEns"})
public class Modules extends AuditableEntity {

    @Id
    private String id;
    
    @EncryptedField
    private String name;

    @EncryptedField
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @EncryptedField
    private Date start_date;
    
    @EncryptedField
    private Date end_date;
    
    private Boolean is_active;
    
    // Companion field for encryption of Boolean is_active
    @EncryptedField
    private String is_active_encrypted;

    @EncryptedField
    private Double note_mo;
    
    @EncryptedField
    private String code_module;
    
    @EncryptedField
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
        //validateDates();
    }

    // // Validation avant la mise à jour
    // @PreUpdate
    // public void validateDates() {
    //     if (projet != null) {
    //         if (start_date.before(projet.getStart_date())) {
    //             throw new ValidationException("La date de début du module ne peut pas être antérieure à celle du projet");
    //         }
            
    //         if (end_date.after(projet.getEnd_date())) {
    //             throw new ValidationException("La date de fin du module ne peut pas dépasser celle du projet");
    //         }
            
    //         if (start_date.after(end_date)) {
    //             throw new ValidationException("La date de début ne peut pas être postérieure à la date de fin");
    //         }
    //     }
    // }

    // // Méthode de validation pour les annotations @Valid
    // @AssertTrue(message = "Les dates du module doivent être comprises dans les dates du projet")
    // public boolean isDatesWithinProjectRange() {
    //     if (projet == null || start_date == null || end_date == null) {
    //         return true; // La validation passe si les données nécessaires ne sont pas disponibles
    //     }
        
    //     return !start_date.before(projet.getStart_date()) && 
    //            !end_date.after(projet.getEnd_date()) &&
    //            !start_date.after(end_date);
    // }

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
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        Modules modules = (Modules) o;
        return Objects.equals(id, modules.id) &&
                Objects.equals(name, modules.name) &&
                Objects.equals(description, modules.description) &&
                Objects.equals(start_date, modules.start_date) &&
                Objects.equals(end_date, modules.end_date) &&
                Objects.equals(is_active, modules.is_active) &&
                Objects.equals(note_mo, modules.note_mo) &&
                Objects.equals(code_module, modules.code_module) &&
                Objects.equals(type, modules.type);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), id, name, description, start_date, end_date, 
                is_active, note_mo, code_module, type);
    }
    
    // Add missing getter methods for audit fields (using Lombok-generated getters)
    public LocalDateTime getLastModifiedDate() {
        return this.getModifiedDate();  // Use Lombok-generated getter
    }
    
    public String getLastModifiedBy() {
        return this.getModifiedBy();  // Use Lombok-generated getter
    }
    
    // Add custom builder method for is_active field
    public static class ModulesBuilder {
        public ModulesBuilder active(boolean isActive) {
            this.is_active = isActive;
            return this;
        }
    }
}