package sumdu.edu.ua.core;

import org.junit.jupiter.api.Test;
import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.domain.Comment;
import sumdu.edu.ua.core.domain.Page;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.core.domain.User;
import sumdu.edu.ua.core.exception.CommentTooOldException;
import sumdu.edu.ua.core.exception.NotFoundException;
import sumdu.edu.ua.core.exception.ValidationException;
import sumdu.edu.ua.core.port.CatalogRepositoryPort;
import sumdu.edu.ua.core.port.CommentRepositoryPort;
import sumdu.edu.ua.core.port.UserRepositoryPort;
import sumdu.edu.ua.core.service.CatalogService;
import sumdu.edu.ua.core.service.CommentService;
import sumdu.edu.ua.core.service.UserService;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CommentServiceTest {

    private static final Instant NOW = Instant.parse("2026-01-10T12:00:00Z");

    private final InMemoryComments repo = new InMemoryComments();
    private final CommentService service = new CommentService(
            repo, new CatalogService(new OneBook()), new UserService(new OneUser(), null), Clock.fixed(NOW, ZoneOffset.UTC));

    @Test
    void addsTrimmedComment() {
        Comment saved = service.add(1, 7, " Гарна книга ");
        assertEquals("olena", saved.getAuthor());
        assertEquals("Гарна книга", saved.getText());
        assertEquals(NOW, saved.getCreatedAt());
    }

    @Test
    void rejectsInvalidComment() {
        assertThrows(ValidationException.class, () -> service.add(1, 7, " "));
        assertThrows(ValidationException.class, () -> service.add(1, 7, null));
        assertThrows(ValidationException.class, () -> service.add(1, 7, "x".repeat(1001)));
        assertThrows(NotFoundException.class, () -> service.add(99, 7, "text"));
        assertThrows(NotFoundException.class, () -> service.add(1, 99, "text"));
        assertTrue(repo.items.isEmpty());
    }

    @Test
    void deletesCommentExactlyAt24Hours() {
        repo.items.add(new Comment(5L, 1, "Кобзар", 7L, "olena", "t", NOW.minus(Duration.ofHours(24))));
        service.delete(1, 5);
        assertTrue(repo.items.isEmpty());
    }

    @Test
    void keepsCommentOlderThan24Hours() {
        repo.items.add(new Comment(5L, 1, "Кобзар", 7L, "olena", "t", NOW.minus(Duration.ofHours(24)).minusSeconds(1)));
        assertThrows(CommentTooOldException.class, () -> service.delete(1, 5));
        assertEquals(1, repo.items.size());
    }

    @Test
    void validatesPageRequest() {
        assertTrue(PageRequest.of(0, 5, "title,desc").descending());
        assertThrows(ValidationException.class, () -> PageRequest.of(-1, 5, "id"));
        assertThrows(ValidationException.class, () -> PageRequest.of(0, 0, "id"));
        assertThrows(ValidationException.class, () -> PageRequest.of(0, 5, "price"));
        assertThrows(ValidationException.class, () -> PageRequest.of(0, 5, "title,up"));
    }

    private static class OneBook implements CatalogRepositoryPort {
        public Page<Book> search(String query, PageRequest request) {
            throw new UnsupportedOperationException();
        }

        public Optional<Book> findById(long id) {
            return id == 1 ? Optional.of(new Book(1L, "Кобзар", "Шевченко", 1840)) : Optional.empty();
        }

        public Book save(Book book) {
            throw new UnsupportedOperationException();
        }

        public void delete(long id) {
            throw new UnsupportedOperationException();
        }
    }

    private static class OneUser implements UserRepositoryPort {
        public List<User> findAll() {
            throw new UnsupportedOperationException();
        }

        public Optional<User> findById(long id) {
            return id == 7 ? Optional.of(new User(7L, "olena", "hash", "USER")) : Optional.empty();
        }

        public Optional<User> findByUsername(String username) {
            throw new UnsupportedOperationException();
        }

        public Optional<User> findByConfirmationCode(String code) {
            throw new UnsupportedOperationException();
        }

        public boolean isTaken(String username, String email) {
            throw new UnsupportedOperationException();
        }

        public User save(User user) {
            throw new UnsupportedOperationException();
        }
    }

    private static class InMemoryComments implements CommentRepositoryPort {
        final List<Comment> items = new ArrayList<>();

        public List<Comment> findByBook(long bookId) {
            return items;
        }

        public List<Comment> findByUser(long userId) {
            return items;
        }

        public Optional<Comment> find(long bookId, long commentId) {
            return items.stream().filter(c -> c.getBookId() == bookId && c.getId() == commentId).findFirst();
        }

        public Comment add(Comment comment) {
            comment.setId(items.size() + 1L);
            items.add(comment);
            return comment;
        }

        public void delete(long bookId, long commentId) {
            items.removeIf(c -> c.getBookId() == bookId && c.getId() == commentId);
        }
    }
}
