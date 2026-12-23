package sumdu.edu.ua.web.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import sumdu.edu.ua.core.port.CommentRepositoryPort;
import sumdu.edu.ua.core.service.CatalogService;
import sumdu.edu.ua.core.service.CommentService;

import java.time.Clock;

/** Біни, які створюються явно, без анотацій на самих класах. */
@Configuration
public class ServiceConfig {

    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    public CommentService commentService(CommentRepositoryPort comments, CatalogService catalog, Clock clock) {
        return new CommentService(comments, catalog, clock);
    }
}
