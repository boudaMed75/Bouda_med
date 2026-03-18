package bouda.med.company.models;

import java.time.LocalDate;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnore;

import bouda.med.company.annotation.encryption.EncryptedField;
import bouda.med.company.models.audit.AuditableEntity;
import bouda.med.company.models.listeners.EncryptionEntityListener;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@EqualsAndHashCode(callSuper = false, exclude = { "result" })
@ToString(exclude = { "result" })
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@EntityListeners(EncryptionEntityListener.class)
public class MecanismSuivre extends AuditableEntity {

    // --- Enums ---

    public enum StatutMecanisme {
        EN_ATTENTE,
        EN_COURS,
        TERMINE,
        ECHOUE
    }

    // --- Champs ---

    @Id
    private String id;

    @EncryptedField
    private String title;

    @EncryptedField
    @Column(columnDefinition = "TEXT")
    private String description;

    @EncryptedField
    private LocalDate dateFinish;

    @EncryptedField
    private Boolean isFinished;

    @EncryptedField
    private Boolean isFailed;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut_mecanisme", length = 20)
    @EncryptedField
    private StatutMecanisme statut;

    @EncryptedField
    @Column(name = "priorite")
    private Integer priorite;

    @EncryptedField
    @Column(name = "pourcentage")
    private Integer pourcentage;

    // --- Relations ---

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "result_id")
    private ResultatRenion result;

    // --- Lifecycle ---

    @PrePersist
    public void generateId() {
        if (this.id == null) {
            this.id = UUID.randomUUID().toString();
        }
        if (this.statut == null) {
            this.statut = StatutMecanisme.EN_ATTENTE;
        }
        if (this.isFinished == null) {
            this.isFinished = false;
        }
        if (this.isFailed == null) {
            this.isFailed = false;
        }
    }

    // --- Méthodes utilitaires ---

    public void marquerTermine() {
        this.statut = StatutMecanisme.TERMINE;
        this.isFinished = true;
        this.isFailed = false;
        this.pourcentage = 100;
    }

    public void marquerEchoue() {
        this.statut = StatutMecanisme.ECHOUE;
        this.isFinished = false;
        this.isFailed = true;
    }

    public void demarrer() {
        this.statut = StatutMecanisme.EN_COURS;
    }
}