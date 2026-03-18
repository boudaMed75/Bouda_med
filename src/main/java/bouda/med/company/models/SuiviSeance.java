package bouda.med.company.models;

import bouda.med.company.annotation.encryption.EncryptedField;
import bouda.med.company.models.audit.AuditableEntity;
import bouda.med.company.models.listeners.EncryptionEntityListener;
import jakarta.persistence.*;
import lombok.*;

import java.util.Date;
import java.util.List;
import java.util.UUID;

@Entity
@EntityListeners(EncryptionEntityListener.class)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true, exclude = {"seancePlanifiee", "seanceDeRemplacement", "progressions"})
@ToString(exclude = {"seancePlanifiee", "seanceDeRemplacement", "progressions"})
public class SuiviSeance extends AuditableEntity {

    @Id
    private String id;

    @Column(name = "numero_semaine")
    private Integer numeroSemaine;

    @Column(name = "date_reelle")
    @EncryptedField
    private Date dateReelle;

    @Column(name = "date_reelle_encrypted")
    private String dateReelle_encrypted;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_reel", nullable = false)
    @Builder.Default
    private Seance.StatusSeance statusReel = Seance.StatusSeance.PLANIFIEE;

    @Column(name = "motif_annulation_ou_report", length = 500)
    private String motifAnnulationOuReport;

    @ManyToOne(optional = false)
    @JoinColumn(name = "seance_planifiee_id", nullable = false)
    private Seance seancePlanifiee;

    @OneToOne
    @JoinColumn(name = "seance_remplacement_id")
    private SuiviSeance seanceDeRemplacement;

    @OneToMany(mappedBy = "suiviSeance", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProgressionPedagogique> progressions;

    @PrePersist
    public void generateId() {
        if (this.id == null) {
            this.id = UUID.randomUUID().toString();
        }
    }
}
