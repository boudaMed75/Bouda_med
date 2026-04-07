package bouda.med.company.models;

import bouda.med.company.annotation.encryption.EncryptedField;
import bouda.med.company.models.audit.AuditableEntity;
import bouda.med.company.models.listeners.EncryptionEntityListener;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.util.List;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@EntityListeners(EncryptionEntityListener.class)
@EqualsAndHashCode(callSuper = true, exclude = { "module", "sousModules", "chapitresCouverts", "submissions", "exercices" })
@ToString(exclude = { "module", "sousModules", "chapitresCouverts", "submissions", "exercices" })
public class TravauxPratiques extends AuditableEntity {

    @Id
    private String id;

    @EncryptedField
    private String titre;

    @EncryptedField
    @Column(columnDefinition = "TEXT")
    private String description;

    @EncryptedField
    @Column(columnDefinition = "TEXT")
    private String objectifs;

    @EncryptedField
    @Column(columnDefinition = "TEXT")
    private String preRequis;

    @EncryptedField
    @Column(columnDefinition = "TEXT")
    private String indications;

    @EncryptedField
    @Column(columnDefinition = "TEXT")
    private String pointsAbordes;

    private String fileUrl;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "module_id")
    private Modules module;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sous_module_id")
    private SousModules sousModules;

    @ManyToMany
    @JoinTable(name = "tp_chapitres", joinColumns = @JoinColumn(name = "tp_id"), inverseJoinColumns = @JoinColumn(name = "chapitre_id"))
    private List<Chapitre> chapitresCouverts;

    @OneToMany(mappedBy = "travauxPratiques", cascade = CascadeType.ALL)
    private List<TPSubmission> submissions;

    @OneToMany(mappedBy = "travauxPratiques", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Exercice> exercices;

    @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JoinColumn(name = "directory_id")
    private bouda.med.company.models.filemanagement.FileDirectory directory;

    @PrePersist
    public void generateId() {
        if (this.id == null) {
            this.id = UUID.randomUUID().toString();
        }
    }
}
