package bouda.med.company.models.habiit_tracker;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "metriques_detaillees")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MetriqueDetaillee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String cle;

    @Column(nullable = false)
    private Double valeur;

    private String unite;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "suivi_quotidien_id", nullable = false)
    private SuiviQuotidien suiviQuotidien;
}
