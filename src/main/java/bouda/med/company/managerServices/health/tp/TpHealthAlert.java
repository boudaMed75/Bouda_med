package bouda.med.company.managerServices.health.tp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * Alerte retournée lorsqu'un sous-module n'a pas le nombre de Travaux Pratiques (TP)
 * attendus en fonction du nombre de semaines écoulées depuis sa date de début.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TpHealthAlert {

    /** Identifiant du sous-module concerné. */
    private String sousModuleId;

    /** Nom du sous-module concerné. */
    private String sousModuleName;

    /** Date de début du sous-module. */
    private Date startDate;

    /** Date de fin du sous-module (ou la date limite d'évaluation). */
    private Date endDate;

    /** Nombre de semaines écoulées depuis la date de début jusqu'à la date de référence. */
    private int weeksElapsed;

    /** Nombre de TPs attendus (1 par semaine écoulée). */
    private int tpsAttendus;

    /** Nombre de TPs effectivement créés. */
    private int tpsCrees;

    /** Nombre de TPs manquants. */
    private int tpsManquants;

    /** Message d'alerte lisible. */
    private String message;
}
