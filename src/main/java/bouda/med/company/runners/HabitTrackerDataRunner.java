package bouda.med.company.runners;

import bouda.med.company.dao.habiit_tracker.HabitudeRepository;
import bouda.med.company.dao.habiit_tracker.PlanificationRepository;
import bouda.med.company.models.habiit_tracker.Habitude;
import bouda.med.company.models.habiit_tracker.Planification;
import bouda.med.company.models.habiit_tracker.TypeHabitude;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.LocalTime;

@RequiredArgsConstructor
@Slf4j
public class HabitTrackerDataRunner implements CommandLineRunner {

        private final HabitudeRepository habitudeRepository;
        private final PlanificationRepository planificationRepository;

        @Override
        public void run(String... args) throws Exception {
                log.info("Cleaning up existing Habit Tracker data...");
                habitudeRepository.deleteAll();
                log.info("Existing data cleaned up.");

                log.info("Initializing Habit Tracker data...");

                createHabitWithPlanification("Hydratation",
                                "Diviser en trois blocs : 1L le matin, 1L l'après-midi, 1L le soir.",
                                TypeHabitude.NUMERIQUE, 3.0, "Litres",
                                LocalTime.of(9, 0), null); // Rappel à 9h pour commencer

                createHabitWithPlanification("Sommeil",
                                "Configurer une alarme de \"fin de journée\" 45 minutes avant le coucher.",
                                TypeHabitude.TEMPOREL, 8.0, "Heures",
                                LocalTime.of(21, 45), LocalTime.of(22, 30)); // Rappel 21h45, Cible 22h30

                createHabitWithPlanification("Running",
                                "Définir un moment non négociable (ex: immédiatement après le réveil).",
                                TypeHabitude.BOOLEEN, 1.0, "Session",
                                LocalTime.of(7, 0), null); // Rappel/Cible 7h

                log.info("Habit Tracker data initialized successfully.");
        }

        private void createHabitWithPlanification(String nom, String description, TypeHabitude type,
                        Double objectif, String unite,
                        LocalTime heureRappel, LocalTime heureCible) {
                Habitude habitude = Habitude.builder()
                                .nom(nom)
                                .description(description)
                                .type(type)
                                .objectif(objectif)
                                .unite(unite)
                                .dateCreation(LocalDateTime.now())
                                .build();

                Habitude savedHabitude = habitudeRepository.save(habitude);
                log.info("Created habit: {}", nom);

                Planification planification = Planification.builder()
                                .heureRappel(heureRappel)
                                .heureCible(heureCible)
                                .estQuotidien(true)
                                .joursActifs("LUNDI,MARDI,MERCREDI,JEUDI,VENDREDI,SAMEDI,DIMANCHE")
                                .habitude(savedHabitude)
                                .build();

                planificationRepository.save(planification);
                log.info("Created planification for habit: {}", nom);
        }
}
