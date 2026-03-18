package bouda.med.company.DTO.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ContentDetailsDto {
    private String objectifs;
    private String preRequis;
    private String indications;
    private String pointsAbordes;
}
