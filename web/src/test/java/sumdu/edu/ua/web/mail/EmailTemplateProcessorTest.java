package sumdu.edu.ua.web.mail;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EmailTemplateProcessorTest {

    private final EmailTemplateProcessor processor =
            new EmailTemplateProcessor(new EmailFreemarkerConfig().freemarkerEmailConfig());

    @Test
    void marksOnlyBooksPublishedBefore2000() {
        assertTrue(render("Кобзар", 1999).contains("Раритетне видання"));
        assertFalse(render("Clean Code", 2000).contains("Раритетне видання"));
    }

    @Test
    void escapesHtmlAndPrintsYearWithoutSeparators() {
        String html = render("<b>Книга</b>", 2018);
        assertTrue(html.contains("&lt;b&gt;Книга&lt;/b&gt;"));
        assertTrue(html.contains("</b> 2018</p>"));
    }

    private String render(String title, int year) {
        return processor.process("new_book.ftl", Map.of("title", title, "author", "Автор", "year", year,
                "added", "2026-01-10 12:00", "logoUrl", "https://example.com/logo.png", "currentYear", 2026));
    }
}
