package sumdu.edu.ua.persistence.adapter;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import sumdu.edu.ua.core.domain.User;
import sumdu.edu.ua.core.port.UserRepositoryPort;
import sumdu.edu.ua.persistence.entity.UserEntity;
import sumdu.edu.ua.persistence.repository.UserRepository;

import java.util.List;
import java.util.Optional;

/** Зв'язує порт користувачів зі Spring Data. */
@Repository
@Transactional
public class UserRepositoryAdapter implements UserRepositoryPort {

    private final UserRepository users;

    public UserRepositoryAdapter(UserRepository users) {
        this.users = users;
    }

    @Override
    public List<User> findAll() {
        return users.findAll(Sort.by("username")).stream().map(UserRepositoryAdapter::toDomain).toList();
    }

    @Override
    public Optional<User> findById(long id) {
        return users.findById(id).map(UserRepositoryAdapter::toDomain);
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return users.findByUsername(username).map(UserRepositoryAdapter::toDomain);
    }

    @Override
    public Optional<User> findByConfirmationCode(String code) {
        return users.findByConfirmationCode(code).map(UserRepositoryAdapter::toDomain);
    }

    @Override
    public boolean isTaken(String username, String email) {
        return users.existsByUsernameOrEmail(username, email);
    }

    @Override
    public User save(User user) {
        UserEntity entity = user.getId() == null
                ? new UserEntity()
                : users.findById(user.getId()).orElseThrow();
        entity.setUsername(user.getUsername());
        entity.setPassword(user.getPassword());
        entity.setRole(user.getRole());
        entity.setEmail(user.getEmail());
        entity.setEnabled(user.isEnabled());
        entity.setConfirmationCode(user.getConfirmationCode());
        return toDomain(users.save(entity));
    }

    private static User toDomain(UserEntity entity) {
        User user = new User(entity.getId(), entity.getUsername(), entity.getPassword(), entity.getRole());
        user.setEmail(entity.getEmail());
        user.setEnabled(entity.isEnabled());
        user.setConfirmationCode(entity.getConfirmationCode());
        return user;
    }
}
