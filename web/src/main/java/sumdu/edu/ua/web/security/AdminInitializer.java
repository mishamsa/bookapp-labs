package sumdu.edu.ua.web.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import sumdu.edu.ua.core.service.UserService;
import sumdu.edu.ua.web.config.AppProperties;

/** Створює першого адміністратора з параметрів середовища. */
@Component
public class AdminInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminInitializer.class);

    private final UserService users;
    private final AppProperties.Admin admin;

    public AdminInitializer(UserService users, AppProperties properties) {
        this.users = users;
        this.admin = properties.admin();
    }

    @Override
    public void run(String... args) {
        if (!admin.password().isBlank() && users.createAdminIfMissing(admin.username(), admin.password())) {
            log.info("Administrator created: {}", admin.username());
        }
    }
}
