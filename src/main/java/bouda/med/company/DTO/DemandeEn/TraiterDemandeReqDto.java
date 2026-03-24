package bouda.med.company.DTO.DemandeEn;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TraiterDemandeReqDto {
    private boolean acceptation;
    private String renionId;
}
