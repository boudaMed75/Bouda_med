package bouda.med.company.managerServices.health.sousModule;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * Alerte retournée lorsqu'un sous-module n'a pas le nombre de chapitres
 * attendus en fonction du nombre de semaines écoulées depuis sa date de début.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SousModuleHealthAlert {

    /** Identifiant du sous-module concerné. */
    private String sousModuleId;

    /** Nom du sous-module concerné. */
    private String sousModuleName;

    /** Date de début du sous-module. */
    private Date startDate;

    /** Nombre de semaines écoulées depuis la date de début. */
    private int weeksElapsed;

    /** Nombre de chapitres attendus (= semaines écoulées). */
    private int chapitresAttendus;

    /** Nombre de chapitres effectivement créés. */
    private int chapitresCrees;

    /** Nombre de chapitres manquants. */
    private int chapitresManquants;

    /** Message d'alerte lisible. */
    private String message;
}
