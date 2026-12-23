package sumdu.edu.ua.persistence.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import sumdu.edu.ua.persistence.entity.CommentEntity;

import java.util.List;
import java.util.Optional;

/** EntityGraph завантажує книгу й автора одним запитом разом із відгуками. */
public interface CommentRepository extends JpaRepository<CommentEntity, Long> {

    @EntityGraph(attributePaths = {"book", "user"})
    List<CommentEntity> findByBookIdOrderByCreatedAtDescIdDesc(Long bookId);

    @EntityGraph(attributePaths = {"book", "user"})
    List<CommentEntity> findByUserIdOrderByCreatedAtDescIdDesc(Long userId);

    @EntityGraph(attributePaths = {"book", "user"})
    Optional<CommentEntity> findByIdAndBookId(Long id, Long bookId);
}
