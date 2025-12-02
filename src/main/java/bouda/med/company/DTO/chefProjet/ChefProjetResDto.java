package bouda.med.company.DTO.chefProjet;

import java.util.Date;

import jakarta.annotation.PostConstruct;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ChefProjetResDto {
    
    private String id; 
    private String projectsName;
    private Date startDate; 
    private Date endDate;
    private boolean isActive;

    // Méthode pour calculer isActive basé sur les dates
    public boolean calculateIsActive() {
        if (startDate == null || endDate == null) {
            return false; // ou throw une exception si les dates sont obligatoires
        }
        
        Date now = new Date();
        return !now.before(startDate) && !now.after(endDate);
    }

   
    @PostConstruct
    public void init() {
        this.isActive = calculateIsActive();
    }
}