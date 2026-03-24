package bouda.med.company.models;

import java.util.Date;
import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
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
public class MecanismSuivre {

    @Id
    private String id;

    private String title;
    private String description;
    private Date dateFinish;
    private Boolean isFinished;
    private Boolean isFailed;

    @ManyToOne
    @JoinColumn(name = "result_id")
    private ResultatRenion result;


    @PrePersist
    public void generateId() {
        this.id = UUID.randomUUID().toString();
    }
}