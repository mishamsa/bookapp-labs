package sumdu.edu.ua.core;

import org.junit.jupiter.api.Test;
import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.domain.Comment;
import sumdu.edu.ua.core.domain.Page;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.core.exception.CommentTooOldException;
import sumdu.edu.ua.core.exception.NotFoundException;
import sumdu.edu.ua.core.exception.ValidationException;
import sumdu.edu.ua.core.port.CatalogRepositoryPort;
import sumdu.edu.ua.core.port.CommentRepositoryPort;
import sumdu.edu.ua.core.service.CatalogService;
import sumdu.edu.ua.core.service.CommentService;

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
            repo, new CatalogService(new OneBook()), Clock.fixed(NOW, ZoneOffset.UTC));

    @Test
    void addsTrimmedComment() {
        Comment saved = service.add(1, " Олена ", " Гарна книга ");
        assertEquals("Олена", saved.getAuthor());
        assertEquals("Гарна книга", saved.getText());
        assertEquals(NOW, saved.getCreatedAt());
    }

    @Test
    void rejectsInvalidComment() {
        assertThrows(ValidationException.class, () -> service.add(1, "", "text"));
        assertThrows(ValidationException.class, () -> service.add(1, "a", null));
        assertThrows(ValidationException.class, () -> service.add(1, "a", "x".repeat(1001)));
        assertThrows(NotFoundException.class, () -> service.add(99, "a", "text"));
        assertTrue(repo.items.isEmpty());
    }

    @Test
    void deletesCommentExactlyAt24Hours() {
        repo.items.add(new Comment(5L, 1, "a", "t", NOW.minus(Duration.ofHours(24))));
        service.delete(1, 5);
        assertTrue(repo.items.isEmpty());
    }

    @Test
    void keepsCommentOlderThan24Hours() {
        repo.items.add(new Comment(5L, 1, "a", "t", NOW.minus(Duration.ofHours(24)).minusSeconds(1)));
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

    private static class InMemoryComments implements CommentRepositoryPort {
        final List<Comment> items = new ArrayList<>();

        public List<Comment> findByBook(long bookId) {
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
