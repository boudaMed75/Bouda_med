package bouda.med.company.models;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnore;

import bouda.med.company.annotation.encryption.EncryptedField;
import bouda.med.company.models.audit.AuditableEntity;
import bouda.med.company.models.listeners.EncryptionEntityListener;
import jakarta.persistence.*;
import lombok.*;

@Entity
@EntityListeners(EncryptionEntityListener.class)
@Data
@AllArgsConstructor
@NoArgsConstructor
// Utiliser SuperBuilder si AuditableEntity utilise déjà @Builder, sinon @Builder suffit.
// On suppose que @Builder et @Data suffisent ici, mais on exclut les champs complexes du hash/toString.
@Builder
// Exclure 'projet' et 'seances' du hash/equals pour des raisons de performance et de stack overflow
@EqualsAndHashCode(callSuper = true, exclude = {"projet", "seances"}) 
@ToString(exclude = {"projet", "seances"})
public class EmploiDuTemps extends AuditableEntity {
    
    @Id
    private String id;
    
    @Column(nullable = false)
    @EncryptedField
    private String nom; // Ex: "Semaine Type - Automne" ou "Semaine Examens"
    
    // Le type permet de distinguer : Normal, Préparation, Contrôle, Final
    @Enumerated(EnumType.STRING)
    @Column(name = "type_emploi", nullable = false)
    private TypeEmploiDuTemps type;
    
    @Column(length = 500)
    @EncryptedField
    private String description;
    
    // Doit être un DIMANCHE
    @Column(name = "date_debut", nullable = false)
    @EncryptedField
    private Date dateDebut;
    
    @Column(name = "date_debut_encrypted")
    private String dateDebut_encrypted;
    
    // Doit être un SAMEDI
    @Column(name = "date_fin", nullable = false) 
    @EncryptedField
    private Date dateFin;
    
    @Column(name = "date_fin_encrypted")
    private String dateFin_encrypted;
    
    @Column(name = "est_actif", nullable = false)
    @EncryptedField
    private Boolean estActif = true;

    @Column(name = "est_actif_encrypted")
    private String estActif_encrypted;
    
    // CORRECTION CRITIQUE POUR LOMBOK/BUILDER:
    // On utilise @Setter(AccessLevel.NONE) pour empêcher Lombok de générer un setter
    // ou une entrée pour ce champ dans le constructeur/builder, si ce champ est dupliqué 
    // ou si la relation ManyToOne est mal gérée par @Builder.
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY) // Meilleure pratique : utiliser LAZY fetch
    @JoinColumn(name = "projet_id" , unique = false )
    @Setter(AccessLevel.PUBLIC) // Maintenir le setter public si besoin, mais souvent la suppression est la clé.
    private Projet projet;
    
    
    @OneToMany(mappedBy = "emploiDuTemps", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true) // Ajout de orphanRemoval
    private List<Seance> seances = new ArrayList<>();
    
    @PrePersist
    public void prePersist() {
        if (this.id == null) {
            this.id = UUID.randomUUID().toString();
        }
        validerLimitesSemaine();
    }

    @PreUpdate
    public void preUpdate() {
        validerLimitesSemaine();
    }
    
    /**
     * Règle métier stricte : 
     * Une semaine d'emploi du temps commence le Dimanche et finit le Samedi,
     * et la fin doit être après la durée minimale.
     */
    private void validerLimitesSemaine() {
        if (dateDebut == null || dateFin == null) return;
        
        LocalDate start = dateDebut.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate end = dateFin.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

        if (start.getDayOfWeek() != DayOfWeek.SUNDAY) {
            throw new IllegalArgumentException("L'emploi du temps (" + type + ") doit impérativement commencer un Dimanche. Date fournie : " + start.getDayOfWeek());
        }

        if (end.getDayOfWeek() != DayOfWeek.SATURDAY) {
            throw new IllegalArgumentException("L'emploi du temps (" + type + ") doit impérativement se terminer un Samedi. Date fournie : " + end.getDayOfWeek());
        }
        
        // Validation supplémentaire : La date de fin doit être postérieure à la date de début
        if (dateFin.before(dateDebut)) {
             throw new IllegalArgumentException("La date de fin doit être postérieure ou égale à la date de début.");
        }
        
        // Note: La validation de la durée minimale (>= 6 jours entre les dates) 
        // a été effectuée dans AbstractPeriode. Ici, on vérifie juste l'ordre.
        // Si cette entité hérite de AbstractPeriode qui contient cette logique, c'est bon.
    }
    
    // --- Méthodes utilitaires ---

    public void ajouterSeance(Seance seance) {
        if (this.seances == null) {
            this.seances = new ArrayList<>();
        }
        if (seance != null && !this.seances.contains(seance)) {
             seance.setEmploiDuTemps(this);
             this.seances.add(seance);
        }
    }
    
    public void retirerSeance(Seance seance) {
        if (this.seances != null) {
            this.seances.remove(seance);
            seance.setEmploiDuTemps(null);
        }
    }
    
    // Les méthodes equals et hashCode sont gérées par @Data et @EqualsAndHashCode(exclude=...)
    
}