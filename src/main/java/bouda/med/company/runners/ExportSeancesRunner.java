package bouda.med.company.runners;

import bouda.med.company.models.Seance;
import bouda.med.company.models.EmploiDuTemps;
import bouda.med.company.models.Modules;
import bouda.med.company.user.User;
import bouda.med.company.repositories.SeanceRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.List;

@Component
public class ExportSeancesRunner implements CommandLineRunner {

    private final SeanceRepository seanceRepository;

    public ExportSeancesRunner(SeanceRepository seanceRepository) {
        this.seanceRepository = seanceRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        System.out.println("========== DÉBUT DE L'EXPORT DES SÉANCES ==========");
        
        List<Seance> seances = seanceRepository.findAll();
        System.out.println("Nombre de séances trouvées : " + seances.size());
        
        String filename = "seances_export.txt";
        
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            writer.println("======================================================");
            writer.println("                 EXPORT DES SÉANCES                   ");
            writer.println("======================================================");
            writer.println();
            
            for (Seance seance : seances) {
                writer.println("SÉANCE ID: " + seance.getId());
                writer.println("  Jour: " + seance.getJourSemaine());
                writer.println("  Heure Début: " + seance.getHeureDebut());
                writer.println("  Heure Fin: " + seance.getHeureFin());
                writer.println("  Salle: " + seance.getSalle());
                writer.println("  Type: " + seance.getTypeSeance());
                writer.println("  Statut: " + seance.getStatusSeance());
                
                EmploiDuTemps emploi = seance.getEmploiDuTemps();
                if (emploi != null) {
                    writer.println("  EMPLOI DU TEMPS:");
                    writer.println("    Nom: " + emploi.getNom());
                    writer.println("    Type: " + emploi.getType());
                    writer.println("    Date Début: " + emploi.getDateDebut());
                    writer.println("    Date Fin: " + emploi.getDateFin());
                } else {
                    writer.println("  EMPLOI DU TEMPS: Non assigné");
                }
                
                Modules module = seance.getModule();
                if (module != null) {
                    writer.println("  MODULE:");
                    writer.println("    Code: " + module.getCode_module());
                    writer.println("    Nom: " + module.getName());
                    writer.println("    Type: " + module.getType());
                    
                    User encadrant = module.getEncadrant();
                    if (encadrant != null) {
                        writer.println("    ENCADRANT:");
                        writer.println("      Nom: " + encadrant.getNom());
                        writer.println("      Prénom: " + encadrant.getPrenom());
                        writer.println("      Email: " + encadrant.getEmail());
                    } else {
                        writer.println("    ENCADRANT: Non assigné");
                    }
                } else {
                    writer.println("  MODULE: Non assigné");
                }
                
                writer.println("------------------------------------------------------");
                writer.println();
            }
            
            System.out.println("Export des séances terminé avec succès dans le fichier : " + filename);
        } catch (Exception e) {
            System.err.println("Erreur lors de l'export des séances: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
