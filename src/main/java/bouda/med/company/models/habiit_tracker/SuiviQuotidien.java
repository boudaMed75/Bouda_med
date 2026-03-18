package bouda.med.company.models.habiit_tracker;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "suivis_quotidiens", uniqueConstraints = {
        @UniqueConstraint(columnNames = { "habitude_id", "dateSuivi" })
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SuiviQuotidien {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDate dateSuivi;

    private Double valeurAtteinte;

    @Column(nullable = false)
    @Builder.Default
    private Boolean estComplete = false;

    private String notes;

    @Builder.Default
    private LocalDateTime dateEnregistrement = LocalDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "habitude_id", nullable = false)
    private Habitude habitude;

    @OneToMany(mappedBy = "suiviQuotidien", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<MetriqueDetaillee> metriquesDetaillees;
}
