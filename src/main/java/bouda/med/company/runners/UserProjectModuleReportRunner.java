package bouda.med.company.runners;

import bouda.med.company.dao.ModulesDao;
import bouda.med.company.models.Modules;
import bouda.med.company.user.TokenDao;
import bouda.med.company.token.Token;
import bouda.med.company.user.User;
import bouda.med.company.user.UserDao;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

/**
 * CommandLineRunner pour supprimer les utilisateurs "user" et leurs modules
 * associés.
 * Le rapport des suppressions est sauvegardé dans un fichier
 * users_projets_modules.txt
 */

@RequiredArgsConstructor
@Slf4j
public class UserProjectModuleReportRunner implements CommandLineRunner {

    private final UserDao userDao;
    private final ModulesDao modulesDao;
    private final TokenDao tokenDao;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        log.info("Démarrage du nettoyage des utilisateurs 'user' et de leurs modules...");

        try {
            // Rechercher tous les utilisateurs dont le nom contient 'user'
            List<User> users = userDao.findAll().stream()
                    .filter(user -> user.getNom() != null && user.getNom().toLowerCase().contains("user"))
                    .toList();

            if (users.isEmpty()) {
                log.info("Aucun utilisateur trouvé avec un nom contenant 'user'");
                return;
            }

            // Créer le fichier de sortie
            String filename = "users_projets_modules.txt";
            try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {

                // En-tête du rapport
                writer.println("=".repeat(120));
                writer.println("RAPPORT DE SUPPRESSION DES UTILISATEURS ET MODULES");
                writer.println("Filtre: Utilisateurs avec nom contenant 'user'");
                writer.println("Action: Suppression de l'utilisateur, de ses tokens et de ses modules dirigés");
                writer.println("=".repeat(120));
                writer.println();

                int totalUserDeleted = 0;
                int totalModuleDeleted = 0;
                int totalTokenDeleted = 0;

                for (User user : users) {
                    writer.println("-".repeat(120));
                    writer.printf("UTILISATEUR À SUPPRIMER: %s %s (ID: %s)%n",
                            user.getNom() != null ? user.getNom() : "N/A",
                            user.getPrenom() != null ? user.getPrenom() : "N/A",
                            user.getId());
                    writer.printf("Email: %s%n", user.getEmail() != null ? user.getEmail() : "N/A");
                    writer.println("-".repeat(120));

                    // 1. Supprimer les tokens de l'utilisateur
                    List<Token> tokens = user.getTokens();
                    if (tokens != null && !tokens.isEmpty()) {
                        writer.printf("  > Suppression de %d tokens associés...%n", tokens.size());
                        tokenDao.deleteAll(tokens);
                        totalTokenDeleted += tokens.size();

                        // Force flush pour s'assurer que les tokens sont supprimés avant l'utilisateur
                        tokenDao.flush();
                    } else {
                        // Fallback si la liste n'est pas chargée, essayer via DAO
                        List<Token> validTokens = tokenDao.findAllValidTokenByUser(user.getId());
                        if (!validTokens.isEmpty()) {
                            writer.printf("  > Suppression de %d tokens valides trouvés via DAO...%n",
                                    validTokens.size());
                            tokenDao.deleteAll(validTokens);
                            totalTokenDeleted += validTokens.size();
                            tokenDao.flush();
                        }
                    }

                    // 2. Récupérer et supprimer les modules encadrés
                    List<Modules> modules = modulesDao.findByEncadrantId(user.getId());
                    if (modules != null && !modules.isEmpty()) {
                        writer.println("\n  MODULES SUPPRIMÉS:");
                        for (Modules module : modules) {
                            writer.printf("    ├─ Module ID: %s%n", module.getId());
                            writer.printf("    │  Nom: %s%n", module.getName() != null ? module.getName() : "N/A");
                            writer.printf("    │  Code Module: %s%n",
                                    module.getCode_module() != null ? module.getCode_module() : "N/A");

                            // Suppression du module
                            modulesDao.delete(module);
                            writer.println("    │  [SUPPRIMÉ]");
                            writer.println("    │");
                            totalModuleDeleted++;
                        }
                        modulesDao.flush();
                    } else {
                        writer.println("\n  MODULES ENCADRÉS: Aucun trouvé");
                    }

                    // 3. Suppression de l'utilisateur
                    userDao.delete(user);
                    writer.println("\n  >> UTILISATEUR SUPPRIMÉ AVEC SUCCÈS");
                    totalUserDeleted++;

                    writer.println();
                }

                // Footer du rapport
                writer.println("=".repeat(120));
                writer.printf("Total utilisateurs supprimés: %d%n", totalUserDeleted);
                writer.printf("Total tokens supprimés: %d%n", totalTokenDeleted);
                writer.printf("Total modules supprimés: %d%n", totalModuleDeleted);
                writer.println("=".repeat(120));

                log.info("Nettoyage terminé: {} utilisateurs, {} tokens, {} modules supprimés",
                        totalUserDeleted, totalTokenDeleted, totalModuleDeleted);
                log.info("Rapport de suppression sauvegardé: {}", filename);

            } catch (IOException e) {
                log.error("Erreur lors de l'écriture du fichier", e);
            }

        } catch (Exception e) {
            log.error("Erreur lors du processus de suppression", e);
            throw e; // Relancer l'exception pour marquer le runner comme échoué si nécessaire
        }
    }
}
