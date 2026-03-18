package bouda.med.company.models.habiit_tracker;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalTime;

@Entity
@Table(name = "planifications")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Planification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalTime heureRappel;

    private LocalTime heureCible;

    @Column(nullable = false)
    @Builder.Default
    private Boolean estQuotidien = true;

    private String joursActifs;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "habitude_id", nullable = false)
    private Habitude habitude;
}
