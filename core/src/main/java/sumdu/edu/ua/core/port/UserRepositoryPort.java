package sumdu.edu.ua.core.port;

import sumdu.edu.ua.core.domain.User;

import java.util.List;
import java.util.Optional;

/** Порт доступу до користувачів. */
public interface UserRepositoryPort {

    List<User> findAll();

    Optional<User> findById(long id);

    Optional<User> findByUsername(String username);

    Optional<User> findByConfirmationCode(String code);

    boolean isTaken(String username, String email);

    User save(User user);
}
