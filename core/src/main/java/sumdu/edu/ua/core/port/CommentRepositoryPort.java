package sumdu.edu.ua.core.port;

import sumdu.edu.ua.core.domain.Comment;

import java.util.List;
import java.util.Optional;

/** Порт доступу до відгуків. */
public interface CommentRepositoryPort {

    /** Відгуки книги, останні зверху. */
    List<Comment> findByBook(long bookId);

    /** Відгуки користувача на всі книги, останні зверху. */
    List<Comment> findByUser(long userId);

    Optional<Comment> find(long bookId, long commentId);

    /** Зберігає відгук і повертає його з присвоєним id. */
    Comment add(Comment comment);

    void delete(long bookId, long commentId);
}
