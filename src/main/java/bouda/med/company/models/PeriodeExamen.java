package bouda.med.company.models;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "periode_examen")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = true, exclude = "projet")
@ToString(exclude = "projet")
public class PeriodeExamen extends AbstractPeriode {

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypeExamen type; // CONTROLE_CONTINU ou FINAL

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "projet_id", nullable = false)
    private Projet projet;
}