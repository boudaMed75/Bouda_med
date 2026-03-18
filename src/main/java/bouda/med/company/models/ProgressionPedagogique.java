package bouda.med.company.models;

import bouda.med.company.models.audit.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true, exclude = {"suiviSeance"})
@ToString(exclude = {"suiviSeance"})
public class ProgressionPedagogique extends AuditableEntity {

    @Id
    private String id;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_contenu", nullable = false)
    private TypeContenu typeContenu;

    @Column(name = "titre_contenu", nullable = false)
    private String titreContenu;

    @Enumerated(EnumType.STRING)
    @Column(name = "etat_progression", nullable = false)
    private EtatProgression etatProgression;

    @Column(name = "description_detaillee", length = 1000)
    private String descriptionDetaillee;

    @Column(name = "pourcentage_avancement")
    private Integer pourcentageAvancement;

    @ManyToOne(optional = false)
    @JoinColumn(name = "suivi_seance_id", nullable = false)
    private SuiviSeance suiviSeance;

    @PrePersist
    public void generateId() {
        if (this.id == null) {
            this.id = UUID.randomUUID().toString();
        }
    }
}
