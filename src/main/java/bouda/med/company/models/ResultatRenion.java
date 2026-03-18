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
@EqualsAndHashCode(callSuper = false, exclude = { "resDemande", "mecanismSuivres" })
@ToString(exclude = { "resDemande", "mecanismSuivres" })
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@EntityListeners(EncryptionEntityListener.class)
public class ResultatRenion extends AuditableEntity {

    // --- Enums ---

    public enum StatutResultat {
        EN_COURS,
        TERMINE,
        ECHOUE,
        EN_ATTENTE
    }

    // --- Champs ---

    @Id
    private String id;

    @EncryptedField
    private String title;

    @EncryptedField
    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "date_start")
    @EncryptedField
    private LocalDate dateStart;

    @Column(name = "end_dates")
    @EncryptedField
    private LocalDate dateEnd;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut_resultat", length = 20)
    @EncryptedField
    private StatutResultat statut;

    @EncryptedField
    @Column(name = "pourcentage_avancement")
    private Integer pourcentageAvancement;

    // --- Relations ---

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "demande_id")
    private DemandeEn resDemande;

    @OneToMany(mappedBy = "result", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MecanismSuivre> mecanismSuivres;

    // --- Lifecycle ---

    @PrePersist
    public void generateId() {
        if (this.id == null) {
            this.id = UUID.randomUUID().toString();
        }
        if (this.statut == null) {
            this.statut = StatutResultat.EN_ATTENTE;
        }
    }

    // --- Méthodes utilitaires ---

    public void marquerTermine() {
        this.statut = StatutResultat.TERMINE;
        this.pourcentageAvancement = 100;
    }

    public void marquerEchoue() {
        this.statut = StatutResultat.ECHOUE;
    }
}