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

    private static User toDomain(UserEntity entity) {
        return new User(entity.getId(), entity.getUsername(), entity.getPassword(), entity.getRole());
    }
}
