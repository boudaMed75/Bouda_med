package bouda.med.company.models;

import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnore;

import bouda.med.company.annotation.encryption.EncryptedField;
import bouda.med.company.models.audit.AuditableEntity;
import bouda.med.company.models.listeners.EncryptionEntityListener;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@EntityListeners(EncryptionEntityListener.class)
@EqualsAndHashCode(callSuper = true, exclude = { "module", "sousModules", "taches", "travauxPratiquesList",
        "travauxDirigesList" })
@ToString(exclude = { "module", "sousModules", "taches", "travauxPratiquesList", "travauxDirigesList" })
public class Chapitre extends AuditableEntity {

    @Id
    private String id;

    @EncryptedField
    private String name;

    @Column(name = "chapitre_order")
    private int order;
    @EncryptedField
    @Column(columnDefinition = "LONGTEXT")
    private String description;

    @EncryptedField
    @Column(columnDefinition = "LONGTEXT")
    private String chapitreContent;

    @Enumerated(EnumType.STRING)
    private bouda.med.company.models.enums.StepType stepType;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "module_id")
    private Modules module;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sous_module_id")
    private SousModules sousModules;

    @OneToMany(mappedBy = "chapitre", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Taches> taches;

    @JsonIgnore
    @ManyToMany(mappedBy = "chapitresCouverts")
    private List<TravauxPratiques> travauxPratiquesList;

    @JsonIgnore
    @ManyToMany(mappedBy = "chapitresCouverts")
    private List<TravauxDiriges> travauxDirigesList;

    @JsonIgnore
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
