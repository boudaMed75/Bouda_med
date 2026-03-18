package bouda.med.company.dto.habiit_tracker.categorie;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategorieRequestDto {

    private String nom;
    private String couleurHex;
    private String icone;
}
