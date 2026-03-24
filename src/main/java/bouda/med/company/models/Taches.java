package bouda.med.company.models;


import bouda.med.company.models.listeners.GenericAuditListener;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity

public class Taches { // Étendez AuditableEntity
    
    @Id
    private String id;

    private int tacheOrder; 
    private String name;
    private String description;
    private Boolean completed;
    private LocalDateTime dateValidation;


    @Lob
    @Column(name = "markdown_content", columnDefinition = "LONGTEXT")
    private String markdownContent;

    @PrePersist
    public void generateId() {
        this.id = UUID.randomUUID().toString();
    }
    
    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "chapitre_id")
    private Chapitre chapitre;
}