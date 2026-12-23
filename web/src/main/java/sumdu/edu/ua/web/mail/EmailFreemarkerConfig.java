package sumdu.edu.ua.web.mail;

import freemarker.core.HTMLOutputFormat;
import freemarker.template.TemplateExceptionHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** FreeMarker для шаблонів листів із каталогу mail-templates. */
@Configuration
public class EmailFreemarkerConfig {

    @Bean
    public freemarker.template.Configuration freemarkerEmailConfig() {
        var cfg = new freemarker.template.Configuration(freemarker.template.Configuration.VERSION_2_3_32);
        cfg.setClassLoaderForTemplateLoading(getClass().getClassLoader(), "/mail-templates/");
        cfg.setDefaultEncoding("UTF-8");
        // Екранує HTML у значеннях змінних
        cfg.setOutputFormat(HTMLOutputFormat.INSTANCE);
        cfg.setTemplateExceptionHandler(TemplateExceptionHandler.RETHROW_HANDLER);
        cfg.setLogTemplateExceptions(false);
        return cfg;
    }
}
