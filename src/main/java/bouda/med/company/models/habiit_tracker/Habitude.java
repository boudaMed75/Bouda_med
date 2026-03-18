package bouda.med.company.models.habiit_tracker;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "habitudes")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Habitude {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nom;

    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypeHabitude type;

    private Double objectif;

    private String unite;

    @Column(updatable = false)
    @Builder.Default
    private LocalDateTime dateCreation = LocalDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categorie_id")
    private Categorie categorie;

    @OneToOne(mappedBy = "habitude", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Planification planification;

    @OneToOne(mappedBy = "habitude", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private JalonEtSerie jalonEtSerie;

    @OneToMany(mappedBy = "habitude", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<SuiviQuotidien> suivisQuotidiens;
}
