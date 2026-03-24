package bouda.med.company;

import bouda.med.company.models.Modules;
import bouda.med.company.models.Projet;
import bouda.med.company.models.ProposalSection;
import bouda.med.company.user.Role;
import bouda.med.company.user.User;
import bouda.med.company.user.UserDao;
import jakarta.transaction.Transactional;
import bouda.med.company.dao.ModulesDao;
import bouda.med.company.dao.ProjetDao;
import bouda.med.company.dao.ProposalSectionRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.UUID;

@SpringBootApplication
public class CompanyApplication {

    public static void main(String[] args) {
        SpringApplication.run(CompanyApplication.class, args);
    }

    // @Bean
    // @Transactional
    // CommandLineRunner createUsers(UserDao userRepository, PasswordEncoder
    // passwordEncoder) {
    // return args -> {
    // try {
    // // Créer l'admin
    // User admin = User.builder()
    // .nom("Admin")
    // .prenom("System")
    // .email("boudamohamed060@gmail.com")
    // .code("ADM001")
    // .passWord(passwordEncoder.encode("admin123"))
    // .is_active(true)
    // .role(Role.ADMIN)
    // .build();

    // userRepository.save(admin);
    // System.out.println("Admin créé: " + admin.getEmail());

    // // Créer 10 utilisateurs
    // for (int i = 1; i <= 10; i++) {
    // User user = User.builder()
    // .nom("User" + i)
    // .prenom("Test" + i)
    // .email("user" + i + "@company.com")
    // .code("USR00" + i)
    // .passWord(passwordEncoder.encode("user123"))
    // .is_active(true)
    // .role(Role.USER) // ou le rôle approprié
    // .build();

    // userRepository.save(user);
    // System.out.println("Utilisateur créé: " + user.getEmail());
    // }

    // System.out.println("Création des utilisateurs terminée !");

    // } catch (Exception e) {
    // System.err.println("Erreur lors de la création des utilisateurs: " +
    // e.getMessage());
    // e.printStackTrace();
    // }
    // };
    // }

    // @Bean
    // @Transactional
    // CommandLineRunner createProjects(UserDao userRepository, ProjetDao
    // projetRepository) {
    // return args -> {
    // try {
    // // Récupérer la liste des IDs des chefs (utilisateurs avec rôle USER)
    // List<String> chefIds = Arrays.asList(
    // "039ba269-3f11-4fc1-8535-bda757717195",
    // "112f1603-1a75-40b3-b072-c49dee624304",
    // "327bd057-578f-440a-bfcb-7bd7b0d8eb1b",
    // "3f9f5314-064b-4713-a8f0-8fedb5a05db6",
    // "5b028fae-2103-45d0-96c2-11c19feff86c",
    // "95e01a59-4e56-44d4-afa7-9a48c99954f4",
    // "c32b4e18-72c0-4589-8956-0cd9858f73a6",
    // "f3d46c8d-ff12-4476-9177-012f74c4f0c1",
    // "f52ceb21-0239-408c-9ff4-906f31bb2fbc",
    // "fee9a2f5-c3c5-4025-86e6-9502d6de354d"
    // );

    // // Liste des projets à créer
    // List<Projet> projets = Arrays.asList(
    // // Projet 1: 06-06-2023 jusqu'à 09-09-2023
    // Projet.builder()
    // .projectID(UUID.randomUUID().toString())
    // .name("Projet Innovation 2023")
    // .description("Projet d'innovation technologique pour l'année 2023")
    // .start_date(java.sql.Date.valueOf("2023-06-06"))
    // .end_date(java.sql.Date.valueOf("2023-09-09"))
    // .isActive(false)
    // .note(16.5)
    // .chef(userRepository.findById(chefIds.get(0)).orElse(null))
    // .build(),

    // // Projet 2: 01-10-2023 jusqu'à 01-01-2024
    // Projet.builder()
    // .projectID(UUID.randomUUID().toString())
    // .name("Projet Automne 2023")
    // .description("Projet de développement pour la saison automnale 2023")
    // .start_date(java.sql.Date.valueOf("2023-10-01"))
    // .end_date(java.sql.Date.valueOf("2024-01-01"))
    // .isActive(false)
    // .note(14.0)
    // .chef(userRepository.findById(chefIds.get(1)).orElse(null))
    // .build(),

    // // Projet 3: 01-02-2024 jusqu'à 18-06-2024
    // Projet.builder()
    // .projectID(UUID.randomUUID().toString())
    // .name("Projet Printemps 2024")
    // .description("Projet de recherche pour le printemps 2024")
    // .start_date(java.sql.Date.valueOf("2024-02-01"))
    // .end_date(java.sql.Date.valueOf("2024-06-18"))
    // .isActive(false)
    // .note(17.2)
    // .chef(userRepository.findById(chefIds.get(2)).orElse(null))
    // .build(),

    // // Projet 4: 01-07-2024 jusqu'à 01-10-2024
    // Projet.builder()
    // .projectID(UUID.randomUUID().toString())
    // .name("Projet Été 2024")
    // .description("Projet estival de développement d'application")
    // .start_date(java.sql.Date.valueOf("2024-07-01"))
    // .end_date(java.sql.Date.valueOf("2024-10-01"))
    // .isActive(true)
    // .note(15.8)
    // .chef(userRepository.findById(chefIds.get(3)).orElse(null))
    // .build(),

    // // Projet 5: 04-11-2024 jusqu'à 27-02-2025
    // Projet.builder()
    // .projectID(UUID.randomUUID().toString())
    // .name("Projet Hiver 2024-2025")
    // .description("Projet hivernal d'analyse de données")
    // .start_date(java.sql.Date.valueOf("2024-11-04"))
    // .end_date(java.sql.Date.valueOf("2025-02-27"))
    // .isActive(true)
    // .note(null)
    // .chef(userRepository.findById(chefIds.get(4)).orElse(null))
    // .build(),

    // // Projet 6: 01-03-2025 jusqu'à 25-07-2025
    // Projet.builder()
    // .projectID(UUID.randomUUID().toString())
    // .name("Projet Printemps 2025")
    // .description("Projet de printemps 2025 pour l'optimisation des processus")
    // .start_date(java.sql.Date.valueOf("2025-03-01"))
    // .end_date(java.sql.Date.valueOf("2025-07-25"))
    // .isActive(true)
    // .note(null)
    // .chef(userRepository.findById(chefIds.get(5)).orElse(null))
    // .build(),

    // // Projet 7: 01-08-2025 jusqu'à 01-10-2025
    // Projet.builder()
    // .projectID(UUID.randomUUID().toString())
    // .name("Projet Fin d'Été 2025")
    // .description("Projet final pour la fin de l'été 2025")
    // .start_date(java.sql.Date.valueOf("2025-08-01"))
    // .end_date(java.sql.Date.valueOf("2025-10-01"))
    // .isActive(true)
    // .note(null)
    // .chef(userRepository.findById(chefIds.get(6)).orElse(null))
    // .build()
    // );

    // // Sauvegarder tous les projets
    // projetRepository.saveAll(projets);
    // System.out.println("Création de " + projets.size() + " projets terminée !");

    // } catch (Exception e) {
    // System.err.println("Erreur lors de la création des projets: " +
    // e.getMessage());
    // e.printStackTrace();
    // }
    // };
    // }

    // @Bean
    // @Transactional
    // CommandLineRunner createModulesForUsers(UserDao userRepository, ModulesDao
    // modulesRepository, ProjetDao projetRepository) {
    // return args -> {
    // try {
    // // IDs des utilisateurs avec rôle USER
    // List<String> userIds = Arrays.asList(
    // "039ba269-3f11-4fc1-8535-bda757717195",
    // "112f1603-1a75-40b3-b072-c49dee624304",
    // "327bd057-578f-440a-bfcb-7bd7b0d8eb1b",
    // "3f9f5314-064b-4713-a8f0-8fedb5a05db6",
    // "5b028fae-2103-45d0-96c2-11c19feff86c",
    // "95e01a59-4e56-44d4-afa7-9a48c99954f4",
    // "c32b4e18-72c0-4589-8956-0cd9858f73a6",
    // "f3d46c8d-ff12-4476-9177-012f74c4f0c1",
    // "f52ceb21-0239-408c-9ff4-906f31bb2fbc",
    // "fee9a2f5-c3c5-4025-86e6-9502d6de354d"
    // );

    // // ID du projet
    // String projectId = "9217f54c-84f6-4518-91f1-d6cc7c029701";

    // // Récupérer le projet
    // Projet projet = projetRepository.findById(projectId)
    // .orElseThrow(() -> new RuntimeException("Projet non trouvé"));

    // // Liste des modules à créer
    // List<String> moduleNames = Arrays.asList(
    // "React", "PHP", "Spring Boot", "Angular", "Node.js",
    // "Vue.js", "Laravel", "Symfony", "Django", "Flutter"
    // );

    // // Créer un module pour chaque utilisateur
    // for (int i = 0; i < userIds.size(); i++) {
    // String userId = userIds.get(i);
    // String moduleName = moduleNames.get(i);

    // // Récupérer l'utilisateur (encadrant)
    // User encadrant = userRepository.findById(userId)
    // .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé: " +
    // userId));

    // // Créer le module
    // Modules module = Modules.builder()
    // .id(UUID.randomUUID().toString())
    // .name(moduleName)
    // .description("Module " + moduleName + " encadré par " + encadrant.getPrenom()
    // + " " + encadrant.getNom())
    // .projet(projet)
    // .encadrant(encadrant)
    // .build();

    // // Sauvegarder le module
    // modulesRepository.save(module);
    // System.out.println("Module créé: " + moduleName + " pour " +
    // encadrant.getEmail());
    // }

    // System.out.println("Création des modules terminée !");

    // } catch (Exception e) {
    // System.err.println("Erreur lors de la création des modules: " +
    // e.getMessage());
    // e.printStackTrace();
    // }
    // };
    // }

    @Bean
    @Transactional
    CommandLineRunner listEncadrantsAndModules(ModulesDao modulesRepository) {
        return args -> {
            System.out.println("\n============ LISTE DES ENCADRANTS ET MODULES ============");

            modulesRepository.findAll().forEach(module -> {
                String nomEncadrant = "Non assigné";
                String emailEncadrant = "";

                if (module.getEncadrant() != null) {
                    nomEncadrant = module.getEncadrant().getPrenom() + " " + module.getEncadrant().getNom();
                    emailEncadrant = " (" + module.getEncadrant().getEmail() + ")";
                }

                System.out.printf("Module: %-20s | Encadrant: %s%s%n",
                        module.getName(),
                        nomEncadrant,
                        emailEncadrant);
            });

            System.out.println("========================================================\n");
        };
    }
}
