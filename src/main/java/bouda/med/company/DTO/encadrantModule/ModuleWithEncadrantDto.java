package bouda.med.company.DTO.encadrantModule;

import java.util.Date;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ModuleWithEncadrantDto {
    private String id;
    private String name;
    private String description;
    private Date start_date;
    private Date end_date;
    private Double note_mo;
    private String code_module;
    private String type;
    private Boolean is_active;
    private Boolean is_sub_module;
    private Boolean has_sub_module;
    private EncadrantSimpleDto encadrant;
}
