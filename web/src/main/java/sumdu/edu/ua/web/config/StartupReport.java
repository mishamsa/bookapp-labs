package sumdu.edu.ua.web.config;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.aop.support.AopUtils;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.web.servlet.DispatcherServletRegistrationBean;
import org.springframework.context.ApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

/** Після запуску показує в лозі параметри й біни застосунку, а також етапи життєвого циклу. */
@Component
public class StartupReport implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(StartupReport.class);

    private final ApplicationContext context;
    private final AppProperties properties;
    private final Environment environment;

    // Ін'єкція через конструктор: залежності обов'язкові й незмінні
    public StartupReport(ApplicationContext context, AppProperties properties, Environment environment) {
        this.context = context;
        this.properties = properties;
        this.environment = environment;
    }

    @PostConstruct
    void created() {
        log.info("Lifecycle: bean created, dependencies injected");
    }

    @Override
    public void run(String... args) {
        log.info("{} started, port={}, defaultPageSize={}", properties.title(),
                environment.getProperty("local.server.port"), properties.defaultPageSize());
        var dispatcher = context.getBean(DispatcherServletRegistrationBean.class);
        log.info("DispatcherServlet is registered as '{}', path={}", dispatcher.getServletName(), dispatcher.getPath());
        for (String name : context.getBeanDefinitionNames()) {
            Class<?> type = AopUtils.getTargetClass(context.getBean(name));
            if (type.getName().startsWith("sumdu.edu.ua")) {
                log.info("Bean: {}", type.getName());
            }
        }
    }

    @PreDestroy
    void destroyed() {
        log.info("Lifecycle: bean destroyed");
    }
}
