package sumdu.edu.ua.persistence;

import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/** Показує Spring, де шукати сутності та репозиторії. */
@Configuration
@EntityScan("sumdu.edu.ua.persistence.entity")
@EnableJpaRepositories("sumdu.edu.ua.persistence.repository")
public class PersistenceConfig {
}
