package sumdu.edu.ua.web.mail;

import freemarker.template.Configuration;
import freemarker.template.TemplateException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.StringWriter;
import java.util.Map;

/** Перетворює шаблон .ftl і модель на готовий HTML. */
@Component
public class EmailTemplateProcessor {

    private final Configuration cfg;

    public EmailTemplateProcessor(@Qualifier("freemarkerEmailConfig") Configuration cfg) {
        this.cfg = cfg;
    }

    public String process(String templateName, Map<String, Object> model) {
        try {
            StringWriter writer = new StringWriter();
            cfg.getTemplate(templateName).process(model, writer);
            return writer.toString();
        } catch (IOException | TemplateException e) {
            throw new IllegalStateException("Cannot render template " + templateName, e);
        }
    }
}
