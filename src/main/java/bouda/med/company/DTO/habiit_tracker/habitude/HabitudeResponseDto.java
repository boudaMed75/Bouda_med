package bouda.med.company.dto.habiit_tracker.habitude;

import bouda.med.company.models.habiit_tracker.TypeHabitude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HabitudeResponseDto {

    private Long id;
    private String nom;
    private String description;
    private TypeHabitude type;
    private Double objectif;
    private String unite;
    private LocalDateTime dateCreation;
    private Long categorieId;
}
