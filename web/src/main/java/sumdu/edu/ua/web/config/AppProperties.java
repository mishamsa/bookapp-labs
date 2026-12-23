package sumdu.edu.ua.web.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/** Власні параметри застосунку з префіксом app. */
@ConfigurationProperties("app")
public record AppProperties(@DefaultValue("BookApp") String title, @DefaultValue("5") int defaultPageSize) {
}
