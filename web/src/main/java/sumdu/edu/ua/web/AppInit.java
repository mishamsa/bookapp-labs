package sumdu.edu.ua.web;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import sumdu.edu.ua.core.port.RepositoryProvider;
import sumdu.edu.ua.core.service.CatalogService;
import sumdu.edu.ua.core.service.CommentService;

import java.time.Clock;
import java.util.ServiceLoader;

/** Збирає сервіси під час запуску застосунку. */
@WebListener
public class AppInit implements ServletContextListener {

    private static final Logger log = LoggerFactory.getLogger(AppInit.class);

    @Override
    public void contextInitialized(ServletContextEvent event) {
        RepositoryProvider repositories = ServiceLoader.load(RepositoryProvider.class)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No RepositoryProvider on the classpath"));
        CatalogService catalog = new CatalogService(repositories.catalog());
        CommentService comments = new CommentService(repositories.comments(), catalog, Clock.systemUTC());

        ServletContext context = event.getServletContext();
        context.setAttribute(CatalogService.class.getName(), catalog);
        context.setAttribute(CommentService.class.getName(), comments);
        log.info("BookApp is ready, repositories: {}", repositories.getClass().getSimpleName());
    }
}
