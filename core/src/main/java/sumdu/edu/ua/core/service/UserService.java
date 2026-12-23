package sumdu.edu.ua.core.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sumdu.edu.ua.core.domain.User;
import sumdu.edu.ua.core.exception.NotFoundException;
import sumdu.edu.ua.core.exception.UserAlreadyExistsException;
import sumdu.edu.ua.core.exception.ValidationException;
import sumdu.edu.ua.core.port.UserRepositoryPort;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.UUID;

/** Робота з користувачами та реєстрація. */
@Service
@Transactional(readOnly = true)
public class UserService {

    private static final String USERNAME = "[A-Za-z0-9._-]{3,64}";
    private static final String EMAIL = "[^@\\s]+@[^@\\s]+\\.[^@\\s]+";
    /** BCrypt враховує лише перші 72 байти пароля. */
    private static final int MAX_PASSWORD_BYTES = 72;

    private final UserRepositoryPort users;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepositoryPort users, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
    }

    public User get(long id) {
        return users.findById(id)
                .orElseThrow(() -> new NotFoundException("User " + id + " not found"));
    }

    public User getByUsername(String username) {
        return users.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("User not found"));
    }

    /**
     * Створює користувача з роллю USER. Пароль зберігається лише як хеш.
     * Якщо потрібне підтвердження, вхід заборонено до виклику confirm().
     */
    @Transactional
    public User register(String username, String email, String password, boolean needsConfirmation) {
        if (username == null || !username.matches(USERNAME)) {
            throw new ValidationException("username is invalid");
        }
        if (email == null || email.length() > 255 || !email.matches(EMAIL)) {
            throw new ValidationException("email is invalid");
        }
        if (password == null || password.length() < 8
                || password.getBytes(StandardCharsets.UTF_8).length > MAX_PASSWORD_BYTES) {
            throw new ValidationException("password length is invalid");
        }
        String normalizedEmail = email.toLowerCase(Locale.ROOT);
        if (users.isTaken(username, normalizedEmail)) {
            throw new UserAlreadyExistsException("username or email is already in use");
        }
        User user = new User(null, username, passwordEncoder.encode(password), "USER");
        user.setEmail(normalizedEmail);
        user.setEnabled(!needsConfirmation);
        user.setConfirmationCode(needsConfirmation ? UUID.randomUUID().toString() : null);
        return users.save(user);
    }

    /** Створює адміністратора, якщо такого логіна ще немає. Повертає true, якщо створено. */
    @Transactional
    public boolean createAdminIfMissing(String username, String password) {
        if (users.findByUsername(username).isPresent()) {
            return false;
        }
        users.save(new User(null, username, passwordEncoder.encode(password), "ADMIN"));
        return true;
    }

    /** Підтверджує адресу. Код діє один раз. */
    @Transactional
    public void confirm(String code) {
        User user = users.findByConfirmationCode(code)
                .orElseThrow(() -> new NotFoundException("Confirmation code not found"));
        user.setEnabled(true);
        user.setConfirmationCode(null);
        users.save(user);
    }
}
