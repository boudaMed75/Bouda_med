package bouda.med.company.models;

import bouda.med.company.annotation.encryption.EncryptedField;
import bouda.med.company.models.audit.AuditableEntity;
import bouda.med.company.models.listeners.EncryptionEntityListener;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@EntityListeners(EncryptionEntityListener.class)
@EqualsAndHashCode(callSuper = true, exclude = { "travauxDiriges", "travauxPratiques" })
@ToString(exclude = { "travauxDiriges", "travauxPratiques" })
public class Exercice extends AuditableEntity {

    @Id
    private String id;

    private int ordre;

    @EncryptedField
    private String titre;

    @EncryptedField
    @Column(columnDefinition = "LONGTEXT")
    private String enonce;

    private Double points;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "td_id")
    private TravauxDiriges travauxDiriges;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tp_id")
    private TravauxPratiques travauxPratiques;

    @PrePersist
    public void generateId() {
        if (this.id == null) {
            this.id = UUID.randomUUID().toString();
        }
    }
}
