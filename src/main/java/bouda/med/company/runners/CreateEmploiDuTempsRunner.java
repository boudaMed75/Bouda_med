package bouda.med.company.runners;

import bouda.med.company.dao.ModulesDao;
import bouda.med.company.dao.ProjetDao;
import bouda.med.company.models.*;
import bouda.med.company.repositories.EmploiDuTempsRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.*;

/**
 * CommandLineRunner pour créer automatiquement l'emploi du temps
 * et les séances pour le projet PROJ-1771094627852.
 * Les modules sont récupérés de la base de données par nom.
 */

@Component
@AllArgsConstructor
@Slf4j

public class CreateEmploiDuTempsRunner implements CommandLineRunner {

        private final ProjetDao projetRepository;
        private final ModulesDao modulesDao;
        private final EmploiDuTempsRepository emploiDuTempsRepository;

        private static final String TARGET_PROJECT_ID = "PROJ-1771094627852";

        @Override
        @Transactional
        public void run(String... args) throws Exception {

                log.info("========== DÉBUT DE LA CRÉATION DE L'EMPLOI DU TEMPS ==========");

                // 1. Récupérer le projet
                Projet projet = projetRepository.findById(TARGET_PROJECT_ID).orElse(null);
                if (projet == null) {
                        log.error("Projet '{}' introuvable. Annulation.", TARGET_PROJECT_ID);
                        return;
                }

                // 2. Récupérer tous les modules du projet
                List<Modules> modulesProjet = modulesDao.findByProjetProjectID(TARGET_PROJECT_ID);
                Map<String, Modules> moduleMap = new HashMap<>();
                for (Modules m : modulesProjet) {
                        if (m.getId() != null) {
                                moduleMap.put(m.getId().toString(), m);
                        }
                }
                log.info("Modules trouvés dans le projet : {}", moduleMap.keySet());

                // 3. Ajuster la date de fin pour qu'elle tombe un Samedi (requis par la
                // validation)
                LocalDate dateDebut = projet.getStart_date().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
                LocalDate dateFin = projet.getEnd_date().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
                if (dateFin.getDayOfWeek() != DayOfWeek.SATURDAY) {
                        int daysUntilSaturday = DayOfWeek.SATURDAY.getValue() - dateFin.getDayOfWeek().getValue();
                        if (daysUntilSaturday <= 0) {
                                daysUntilSaturday += 7;
                        }
                        dateFin = dateFin.plusDays(daysUntilSaturday);
                        log.info("Date de fin ajustée au samedi suivant : {}", dateFin);
                }

                // 4. Créer l'EmploiDuTemps
                EmploiDuTemps edt = EmploiDuTemps.builder()
                                .nom(projet.getName())
                                .type(TypeEmploiDuTemps.NORMAL)
                                .description("Emploi du temps - " + projet.getName())
                                .dateDebut(Date.from(dateDebut.atStartOfDay(ZoneId.systemDefault()).toInstant()))
                                .dateFin(Date.from(dateFin.atStartOfDay(ZoneId.systemDefault()).toInstant()))
                                .estActif(true)
                                .projet(projet)
                                .seances(new ArrayList<>())
                                .build();

                // 4. Créer les séances basées sur l'emploi du temps

                // === LUNDI ===
                creerSeance(edt, moduleMap, "b0b868ea-f3e2-490d-a661-a4811b558daa", Seance.JourSemaine.LUNDI,
                                LocalTime.of(10, 15), LocalTime.of(11, 45), Seance.TypeSeance.COURS, "AMPHI 5", null);
                creerSeance(edt, moduleMap, "b0b868ea-f3e2-490d-a661-a4811b558daa", Seance.JourSemaine.LUNDI,
                                LocalTime.of(13, 30), LocalTime.of(15, 30), Seance.TypeSeance.TP, "AR10", null);

                // === MARDI ===
                creerSeance(edt, moduleMap, "acf4e5c3-3362-4a42-af95-d86486e881e2", Seance.JourSemaine.MARDI,
                                LocalTime.of(8, 30), LocalTime.of(10, 0), Seance.TypeSeance.COURS, "AMPHI 5", null);
                creerSeance(edt, moduleMap, "a3bda0ab-61a9-4ced-9aba-81808b2bc9a5", Seance.JourSemaine.MARDI,
                                LocalTime.of(10, 15), LocalTime.of(11, 45), Seance.TypeSeance.COURS, "AMPHI 5", null);
                creerSeance(edt, moduleMap, "a3bda0ab-61a9-4ced-9aba-81808b2bc9a5", Seance.JourSemaine.MARDI,
                                LocalTime.of(13, 30), LocalTime.of(15, 30), Seance.TypeSeance.TP, "AR10", null);
                creerSeance(edt, moduleMap, "acf4e5c3-3362-4a42-af95-d86486e881e2", Seance.JourSemaine.MARDI,
                                LocalTime.of(15, 45), LocalTime.of(17, 45), Seance.TypeSeance.TP, "AR10", null);

                // === MERCREDI ===
                creerSeance(edt, moduleMap, "08f76352-f056-4218-b78c-a1d005e2db18", Seance.JourSemaine.MERCREDI,
                                LocalTime.of(8, 30), LocalTime.of(10, 0), Seance.TypeSeance.COURS, "AMPHI 5", null);
                creerSeance(edt, moduleMap, "93bceed2-908d-407e-a587-e1231910e8d5", Seance.JourSemaine.MERCREDI,
                                LocalTime.of(14, 0), LocalTime.of(15, 30), Seance.TypeSeance.COURS, "À désigner", null);
                creerSeance(edt, moduleMap, "08f76352-f056-4218-b78c-a1d005e2db18", Seance.JourSemaine.MERCREDI,
                                LocalTime.of(15, 45), LocalTime.of(17, 45), Seance.TypeSeance.TP, "AR10", null);

                // === JEUDI ===
                creerSeance(edt, moduleMap, "a7092538-7d6d-4416-9f4d-ebed040234fb", Seance.JourSemaine.JEUDI,
                                LocalTime.of(8, 30), LocalTime.of(10, 0), Seance.TypeSeance.COURS, "AMPHI 5", null);
                creerSeance(edt, moduleMap, "a7092538-7d6d-4416-9f4d-ebed040234fb", Seance.JourSemaine.JEUDI,
                                LocalTime.of(10, 15), LocalTime.of(12, 15), Seance.TypeSeance.TP, "AR10", null);
                creerSeance(edt, moduleMap, "5e02709a-a9b0-45a1-8d3b-196a227ff40b", Seance.JourSemaine.JEUDI,
                                LocalTime.of(15, 45), LocalTime.of(17, 15), Seance.TypeSeance.COURS, "AMPHI 5", null);

                // === VENDREDI ===
                creerSeance(edt, moduleMap, "53861cc9-fa97-47a9-b28a-33ded0b694ad", Seance.JourSemaine.VENDREDI,
                                LocalTime.of(8, 30), LocalTime.of(10, 0), Seance.TypeSeance.COURS, "AMPHI 5",
                                "Anglais 4");
                creerSeance(edt, moduleMap, "53861cc9-fa97-47a9-b28a-33ded0b694ad", Seance.JourSemaine.VENDREDI,
                                LocalTime.of(10, 15), LocalTime.of(11, 45), Seance.TypeSeance.COURS, "AMPHI 5",
                                "Français 4");

                // 5. Sauvegarder
                emploiDuTempsRepository.save(edt);

                log.info("========== RÉSUMÉ ==========");
                log.info("Emploi du temps créé : {}", edt.getNom());
                log.info("Type : {}", edt.getType());
                log.info("Nombre de séances : {}", edt.getSeances().size());
                log.info("========== FIN DE LA CRÉATION DE L'EMPLOI DU TEMPS ==========");
        }

        private void creerSeance(EmploiDuTemps edt, Map<String, Modules> moduleMap,
                        String moduleId, Seance.JourSemaine jour,
                        LocalTime heureDebut, LocalTime heureFin,
                        Seance.TypeSeance type, String salle, String notes) {

                Modules module = moduleMap.get(moduleId);
                if (module == null) {
                        log.warn("Module ID '{}' non trouvé dans la base de données. Séance créée sans module.",
                                        moduleId);
                }

                Seance seance = Seance.builder()
                                .jourSemaine(jour)
                                .heureDebut(heureDebut)
                                .heureFin(heureFin)
                                .typeSeance(type)
                                .salle(salle)
                                .notes(notes)
                                .statusSeance(Seance.StatusSeance.PLANIFIEE)
                                .module(module)
                                .emploiDuTemps(edt)
                                .build();

                edt.getSeances().add(seance);
                log.info("Séance créée : module={} - {} {} ({}-{}) en {} notes={}",
                                moduleId, jour, type, heureDebut, heureFin, salle, notes);
        }
}
