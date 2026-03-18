package bouda.med.company.runners;

import bouda.med.company.dao.ProjetDao;
import bouda.med.company.dao.RenionDao;
import bouda.med.company.models.Projet;
import bouda.med.company.models.Renion;
import bouda.med.company.models.Renion.TypeReunion;
import bouda.med.company.models.Renion.StatutReunion;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;

/**
 * CommandLineRunner pour créer automatiquement :
 * 1. La réunion de lancement de projet le 22 février 2026
 * 2. Les réunions mensuelles le premier samedi de chaque mois
 * (de mars 2026 à décembre 2026)
 *
 * Pour le projet : PROJ-1771094627852
 */

@AllArgsConstructor
@Slf4j
public class CreateProjectRenionsRunner implements CommandLineRunner {

    private final RenionDao renionRepository;
    private final ProjetDao projetRepository;

    private static final String TARGET_PROJECT_ID = "PROJ-1771094627852";

    @Override
    @Transactional
    public void run(String... args) throws Exception {

        log.info("========== DÉBUT DE LA CRÉATION DES RÉUNIONS ==========");
        log.info("Projet cible : {}", TARGET_PROJECT_ID);

        // 1. Récupérer le projet
        Projet projet = projetRepository.findById(TARGET_PROJECT_ID)
                .orElse(null);

        if (projet == null) {
            log.error("ERREUR : Projet '{}' introuvable. Annulation.", TARGET_PROJECT_ID);
            return;
        }

        // 1.5. Supprimer les réunions existantes pour nettoyer la base (et les entités
        // en relation)
        List<Renion> anciennesRenions = renionRepository.findByProjetRenion(projet);
        if (anciennesRenions != null && !anciennesRenions.isEmpty()) {
            log.info("Suppression de {} anciennes réunions liées au projet {}", anciennesRenions.size(),
                    TARGET_PROJECT_ID);
            renionRepository.deleteAll(anciennesRenions);
            renionRepository.flush(); // S'assurer que la suppression est exécutée avant l'insertion
        }

        List<Renion> reunionsToSave = new ArrayList<>();

        // =============================================
        // 2. Réunion de lancement de projet - 22 Février 2026
        // =============================================
        LocalDate dateLancement = LocalDate.of(2026, 2, 22);
        Renion reunionLancement = Renion.builder()
                .date(dateLancement)
                .titre("Réunion de Lancement du Projet")
                .type(TypeReunion.LANCEMENT_PROJET)
                .statut(StatutReunion.PLANIFIEE)
                .dateHeure(LocalTime.of(10, 0)) // 10h00
                .lieu("Salle de conférence principale")
                .duree(2)
                .compteRenduFait(false)
                .projetRenion(projet)
                .build();

        reunionsToSave.add(reunionLancement);
        log.info("Réunion de lancement créée pour le : {}", dateLancement);

        // =============================================
        // 3. Réunions mensuelles - Premier samedi de chaque mois
        // (de Mars 2026 à Juin 2026)
        // =============================================
        int annee = 2026;
        for (int mois = 3; mois <= 6; mois++) {
            // Calculer le premier samedi du mois
            LocalDate premierJourDuMois = LocalDate.of(annee, mois, 1);
            LocalDate premierSamedi = premierJourDuMois.with(
                    TemporalAdjusters.firstInMonth(DayOfWeek.SATURDAY));

            Renion reunionMensuelle = Renion.builder()
                    .date(premierSamedi)
                    .titre("Réunion Mensuelle - " + premierSamedi.getMonth().name() + " " + annee)
                    .type(TypeReunion.MENSUELLE)
                    .statut(StatutReunion.PLANIFIEE)
                    .dateHeure(LocalTime.of(10, 0)) // 10h00
                    .lieu("Salle de conférence")
                    .duree(2)
                    .compteRenduFait(false)
                    .projetRenion(projet)
                    .build();

            reunionsToSave.add(reunionMensuelle);
            log.info("Réunion mensuelle créée pour le : {} ({})", premierSamedi, premierSamedi.getDayOfWeek());
        }

        // =============================================
        // 4. Sauvegarder toutes les réunions
        // =============================================
        renionRepository.saveAll(reunionsToSave);

        log.info("========== RÉSUMÉ ==========");
        log.info("Total réunions créées : {}", reunionsToSave.size());
        log.info("  - 1 réunion de lancement (22/02/2026)");
        log.info("  - {} réunions mensuelles (premier samedi de mars à juin 2026)", reunionsToSave.size() - 1);
        log.info("========== FIN DE LA CRÉATION DES RÉUNIONS ==========");
    }
}
