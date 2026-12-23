package sumdu.edu.ua.web.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AbstractAuthenticationFailureEvent;
import org.springframework.security.authentication.event.InteractiveAuthenticationSuccessEvent;
import org.springframework.security.authentication.event.LogoutSuccessEvent;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

/** Записує в лог входи, невдалі спроби та виходи. */
@Component
public class SecurityAuditListener {

    private static final Logger log = LoggerFactory.getLogger(SecurityAuditListener.class);

    @EventListener
    public void onLogin(InteractiveAuthenticationSuccessEvent event) {
        log.info("Login: user={}", name(event.getAuthentication()));
    }

    @EventListener
    public void onFailure(AbstractAuthenticationFailureEvent event) {
        log.warn("Login failed: user={}, reason={}", name(event.getAuthentication()),
                event.getException().getClass().getSimpleName());
    }

    @EventListener
    public void onLogout(LogoutSuccessEvent event) {
        log.info("Logout: user={}", name(event.getAuthentication()));
    }

    /** Логін вводить користувач, тому переноси рядків прибираємо. */
    private static String name(Authentication authentication) {
        return authentication.getName().replaceAll("[\\r\\n]+", " ");
    }
}
