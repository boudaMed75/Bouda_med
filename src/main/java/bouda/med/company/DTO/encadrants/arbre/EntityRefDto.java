package bouda.med.company.DTO.encadrants.arbre;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Référence légère d'une entité : uniquement son identifiant et son libellé.
 * Utilisé pour Chapitre (name), TravauxDiriges (titre) et TravauxPratiques (titre).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EntityRefDto {
    private String id;
    /** Nom ou titre de l'entité (name pour Chapitre, titre pour TD/TP). */
    private String label;
}
