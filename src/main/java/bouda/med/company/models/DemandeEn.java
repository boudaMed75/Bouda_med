package bouda.med.company.models;

import java.time.LocalDate;
import java.util.List;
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
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@EqualsAndHashCode(callSuper = false, exclude = { "demandeRenion", "demandedModel", "resultatRenions" })
@ToString(exclude = { "demandeRenion", "demandedModel", "resultatRenions" })
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@EntityListeners(EncryptionEntityListener.class)
public class DemandeEn extends AuditableEntity {

    // --- Enums ---

    public enum TypeDemande {
        URGENT,
        NORMAL
    }

    public enum StatutDemande {
        EN_ATTENTE,
        ACCEPTEE,
        REFUSEE,
        EN_COURS
    }

    // --- Champs ---

    @Id
    private String id;

    @EncryptedField
    private String titre;

    @EncryptedField
    @Column(columnDefinition = "TEXT")
    private String description;

    @EncryptedField
    private LocalDate dateDemande;

    @Column(name = "acceptation", nullable = true)
    @EncryptedField
    private Boolean acceptation;

    @EncryptedField
    private LocalDate dateAcceptation;

    @Enumerated(EnumType.STRING)
    @EncryptedField
    private TypeDemande typeDemande;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut_demande", length = 20)
    @EncryptedField
    private StatutDemande statut;

    // --- Relations ---

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "renion_id")
    private Renion demandeRenion;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "module_id")
    private Modules demandedModel;

    @OneToMany(mappedBy = "resDemande", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ResultatRenion> resultatRenions;

    // --- Lifecycle ---

    @PrePersist
    public void generateId() {
        if (this.id == null) {
            this.id = UUID.randomUUID().toString();
        }
        if (this.statut == null) {
            this.statut = StatutDemande.EN_ATTENTE;
        }
        if (this.dateDemande == null) {
            this.dateDemande = LocalDate.now();
        }
    }

    // --- Méthodes utilitaires ---

    public void accepter() {
        this.acceptation = true;
        this.statut = StatutDemande.ACCEPTEE;
        this.dateAcceptation = LocalDate.now();
    }

    public void refuser() {
        this.acceptation = false;
        this.statut = StatutDemande.REFUSEE;
        this.dateAcceptation = LocalDate.now();
    }
}