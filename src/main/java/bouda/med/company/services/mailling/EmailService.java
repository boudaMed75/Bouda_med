package bouda.med.company.services.mailling;

import java.io.File;
import java.util.List;
import java.util.Map;

public interface EmailService {
    
    void envoyerEmailSimple(String to, String subject, String content);
    
    void envoyerEmailHtml(String to, String subject, String htmlContent);
    
    void envoyerEmailAvecPiecesJointes(String to, String subject, String htmlContent, 
                                      List<File> piecesJointes);
    
    void envoyerEmailAvecTemplate(String to, String subject, String templateName, 
                                 Map<String, Object> variables);
}