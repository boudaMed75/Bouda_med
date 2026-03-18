package bouda.med.company.models;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.UUID;

import bouda.med.company.annotation.encryption.EncryptedField;
import bouda.med.company.models.audit.AuditableEntity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

@MappedSuperclass
@Data
@EqualsAndHashCode(callSuper = true)
public abstract class AbstractPeriode extends AuditableEntity {

    @Id
    private String id;

    @EncryptedField
    @Column(nullable = false)
    private Date dateDebut;

    @EncryptedField
    @Column(nullable = false)
    private Date dateFin;

    // Suppression de l'ancienne méthode generateId() et de la duplication de @PrePersist.
    // Tout est regroupé ci-dessous.

    @PrePersist
    @PreUpdate
    public void handlePersistAndValidation() {
        // 1. Logique de génération d'ID (Uniquement si l'ID est manquant)
        if (this.id == null) {
            this.id = UUID.randomUUID().toString();
        }

        // 2. Logique de validation métier
        if (dateDebut == null || dateFin == null) {
            // Si les dates sont nulles, la validation ne peut pas se faire, mais l'entité
            // pourrait être sauvée si les colonnes ne sont pas nullable dans la BDD,
            // ou si la méthode est appelée avant que les setters ne soient exécutés.
            // Cependant, Column(nullable = false) garantit qu'elles ne seront pas nulles
            // à la fin du cycle de persistance. Ici, on s'assure qu'elles existent.
            return; 
        }

        // Conversion Date -> LocalDate pour la manipulation facile des jours
        LocalDate start = dateDebut.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate end = dateFin.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

        // Règle 1 : Doit commencer un Dimanche
        if (start.getDayOfWeek() != DayOfWeek.SUNDAY) {
            throw new IllegalArgumentException("La période doit impérativement commencer un Dimanche.");
        }

        // Règle 2 : Doit se terminer un Samedi
        if (end.getDayOfWeek() != DayOfWeek.SATURDAY) {
            throw new IllegalArgumentException("La période doit impérativement se terminer un Samedi.");
        }

        // Règle 3 & 4 : Durée minimale et ordre des dates
        long daysBetween = ChronoUnit.DAYS.between(start, end);

        if (daysBetween < 0) {
            throw new IllegalArgumentException("La date de début ne peut pas être après la date de fin.");
        }
        
        // La durée minimale doit être de 6 jours (Dimanche au Samedi suivant)
        if (daysBetween < 6) { 
            throw new IllegalArgumentException("La période doit durer au minimum une semaine complète (du Dimanche au Samedi suivant), soit au moins 7 jours inclus.");
        }
    }
}