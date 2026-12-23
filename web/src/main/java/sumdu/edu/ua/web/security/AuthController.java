package sumdu.edu.ua.web.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.util.UriComponentsBuilder;
import sumdu.edu.ua.core.domain.User;
import sumdu.edu.ua.core.exception.UserAlreadyExistsException;
import sumdu.edu.ua.core.exception.ValidationException;
import sumdu.edu.ua.core.service.UserService;
import sumdu.edu.ua.web.config.AppProperties;
import sumdu.edu.ua.web.mail.MailService;

/** Сторінки входу й реєстрації. Сам вхід (POST /login) обробляє Spring Security. */
@Controller
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    private final UserService users;
    private final MailService mailService;
    private final AppProperties properties;

    public AuthController(UserService users, MailService mailService, AppProperties properties) {
        this.users = users;
        this.mailService = mailService;
        this.properties = properties;
    }

    @GetMapping("/login")
    public String login() {
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerForm() {
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@RequestParam String username, @RequestParam String email,
                           @RequestParam String password, Model model) {
        boolean confirm = properties.registration().confirmEmail();
        try {
            User user = users.register(username, email, password, confirm);
            log.info("User registered: id={}, confirmed={}", user.getId(), user.isEnabled());
            if (confirm) {
                String link = UriComponentsBuilder.fromHttpUrl(properties.baseUrl())
                        .path("/confirm").queryParam("code", user.getConfirmationCode()).toUriString();
                mailService.sendConfirmationEmail(user.getEmail(), user.getUsername(), link);
            }
        } catch (ValidationException | UserAlreadyExistsException e) {
            log.warn("Registration rejected: {}", e.getMessage());
            model.addAttribute("errorKey", e instanceof ValidationException ? "auth.invalid" : "auth.taken");
            model.addAttribute("username", username);
            model.addAttribute("email", email);
            return "auth/register";
        }
        return confirm ? "redirect:/login?check" : "redirect:/login?registered";
    }

    @GetMapping("/confirm")
    public String confirm(@RequestParam String code) {
        users.confirm(code);
        log.info("Email confirmed");
        return "redirect:/login?confirmed";
    }
}
