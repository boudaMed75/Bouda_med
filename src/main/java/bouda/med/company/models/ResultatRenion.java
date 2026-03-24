package bouda.med.company.models;

import java.sql.Date;
import java.util.List;
import java.util.UUID;

import org.hibernate.annotations.ManyToAny;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity

public class ResultatRenion {

    @Id
    private String id;

    private String title ;

    private String description ; 

    @Column(name = "date_start") // This maintains compatibility with your database column
    private Date dateStart;

    @Column(name = "end_dates")
    private Date dateEnd ;

    

    // Demande
    @ManyToOne
    @JoinColumn(name = "demande_id")
    private DemandeEn resDemande ;

    // MECANISME A SUIVRE
    @OneToMany(mappedBy = "result",fetch = FetchType.LAZY,cascade = CascadeType.ALL)
    private List<MecanismSuivre> mecanismSuivres;

    @PrePersist
    public void generateId() {
        this.id = UUID.randomUUID().toString();
    }
    
}
