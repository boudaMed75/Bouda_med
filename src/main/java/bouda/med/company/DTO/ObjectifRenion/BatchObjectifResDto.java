package bouda.med.company.DTO.ObjectifRenion;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class BatchObjectifResDto {
    private List<ObjectifResDto> succes;
    private List<ObjectifEchecDto> echecs;
}
