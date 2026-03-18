package bouda.med.company.dto.habiit_tracker.habitude;

import bouda.med.company.models.habiit_tracker.TypeHabitude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HabitudeRequestDto {

    private String nom;
    private String description;
    private TypeHabitude type;
    private Double objectif;
    private String unite;
    private Long categorieId;
}
