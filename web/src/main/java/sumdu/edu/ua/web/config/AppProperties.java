package sumdu.edu.ua.web.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/** Власні параметри застосунку з префіксом app. */
@ConfigurationProperties("app")
public record AppProperties(@DefaultValue("BookApp") String title, @DefaultValue("5") int defaultPageSize,
                            @DefaultValue("http://localhost:8080") String baseUrl,
                            @DefaultValue Admin admin,
                            @DefaultValue Registration registration,
                            @DefaultValue Mail mail) {

    public record Admin(@DefaultValue("admin") String username, @DefaultValue("") String password) {
    }

    public record Registration(@DefaultValue("false") boolean confirmEmail) {
    }

    /** Параметри листів. */
    public record Mail(@DefaultValue("") String to, @DefaultValue("") String from, @DefaultValue("") String logoUrl) {
    }
}
