package bouda.med.company.models.habiit_tracker;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "jalons_series")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JalonEtSerie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    @Builder.Default
    private Integer serieActuelle = 0;

    @Column(nullable = false)
    @Builder.Default
    private Integer meilleureSerie = 0;

    private LocalDate dateDerniereValidation;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "habitude_id", nullable = false)
    private Habitude habitude;
}
