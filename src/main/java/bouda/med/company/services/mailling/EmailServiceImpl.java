package bouda.med.company.services.mailling;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

import java.io.File;
import java.util.List;
import java.util.Map;

@Service
public class EmailServiceImpl implements EmailService {

    @Autowired
    private JavaMailSender mailSender;
    
    @Autowired
    private TemplateEngine templateEngine;
    
    @Value("${app.email.from}")
    private String fromEmail;

    @Override
    public void envoyerEmailSimple(String to, String subject, String content) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, "utf-8");
            
            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(content, false); // false = texte simple
            
            mailSender.send(message);
        } catch (MessagingException e) {
            throw new RuntimeException("Erreur lors de l'envoi de l'email", e);
        }
    }

    @Override
    public void envoyerEmailHtml(String to, String subject, String htmlContent) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, "utf-8");
            
            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlContent, true); // true = contenu HTML
            
            mailSender.send(message);
        } catch (MessagingException e) {
            throw new RuntimeException("Erreur lors de l'envoi de l'email HTML", e);
        }
    }

    @Override
    public void envoyerEmailAvecPiecesJointes(String to, String subject, 
                                             String htmlContent, List<File> piecesJointes) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "utf-8");
            
            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);
            
            // Ajouter les pièces jointes
            if (piecesJointes != null) {
                for (File piece : piecesJointes) {
                    if (piece.exists()) {
                        FileSystemResource file = new FileSystemResource(piece);
                        helper.addAttachment(piece.getName(), file);
                    }
                }
            }
            
            mailSender.send(message);
        } catch (MessagingException e) {
            throw new RuntimeException("Erreur lors de l'envoi de l'email avec pièces jointes", e);
        }
    }

    @Override
    public void envoyerEmailAvecTemplate(String to, String subject, String templateName, 
                                        Map<String, Object> variables) {
        try {
            // Préparer le contexte Thymeleaf
            Context context = new Context();
            if (variables != null) {
                variables.forEach(context::setVariable);
            }
            
            // Générer le contenu HTML à partir du template
            String htmlContent = templateEngine.process(templateName, context);
            
            // Envoyer l'email
            envoyerEmailHtml(to, subject, htmlContent);
            
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de l'envoi de l'email avec template", e);
        }
    }
}