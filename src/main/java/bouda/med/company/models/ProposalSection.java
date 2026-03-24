package bouda.med.company.models;
// File: src/main/java/com/example/proposal/model/ProposalSection.java


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity

public class ProposalSection {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String header;
    private String type;
    private String status;
    private String target;
    @Column(name = "section_limit")
    private String limit;
    private String reviewer;
}