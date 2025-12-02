package bouda.med.company.services.markdowmn;





import org.springframework.stereotype.Service;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;
import org.commonmark.node.Node;

@Service
public class MarkdownValidationService {

    private final Parser parser;
    private final HtmlRenderer renderer;

    public MarkdownValidationService() {
        this.parser = Parser.builder().build();
        this.renderer = HtmlRenderer.builder().build();
    }

    /**
     * Valide que le markdown est syntaxiquement correct
     */
    public boolean isValidMarkdown(String markdownContent) {
        if (markdownContent == null || markdownContent.trim().isEmpty()) {
            return true; // Le contenu vide est considéré comme valide
        }
        
        try {
            // Parse le markdown pour vérifier la syntaxe
            Node document = parser.parse(markdownContent);
            // Si le parsing réussit sans exception, c'est valide
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Convertit le markdown en HTML pour prévisualisation
     */
    public String convertToHtml(String markdownContent) {
        if (markdownContent == null || markdownContent.trim().isEmpty()) {
            return "";
        }
        
        try {
            Node document = parser.parse(markdownContent);
            return renderer.render(document);
        } catch (Exception e) {
            throw new IllegalArgumentException("Markdown invalide: " + e.getMessage());
        }
    }
}