package sumdu.edu.ua.core;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.domain.Comment;
import sumdu.edu.ua.core.domain.User;
import sumdu.edu.ua.core.exception.BookNotFoundException;
import sumdu.edu.ua.core.exception.CommentTooOldException;
import sumdu.edu.ua.core.exception.InvalidCommentDeleteException;
import sumdu.edu.ua.core.exception.InvalidCommentTextException;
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
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class CommentServiceTest {

    private static final Instant NOW = Instant.parse("2026-01-10T12:00:00Z");

    private final CommentRepositoryPort repo = mock(CommentRepositoryPort.class);
    private final CatalogRepositoryPort books = mock(CatalogRepositoryPort.class);
    private final UserRepositoryPort users = mock(UserRepositoryPort.class);
    private final CommentService service = new CommentService(repo, new CatalogService(books),
            new UserService(users, null), Clock.fixed(NOW, ZoneOffset.UTC));

    @BeforeEach
    void setUp() {
        when(books.findById(1)).thenReturn(Optional.of(new Book(1L, "Кобзар", "Тарас Шевченко", 1840)));
        when(users.findById(7)).thenReturn(Optional.of(new User(7L, "olena", "hash", "USER")));
        when(repo.add(any())).thenAnswer(call -> call.getArgument(0));
    }

    @ParameterizedTest
    @CsvSource({"0, 2", "-1, 2", "1, 0", "1, -5"})
    void rejectsInvalidIds(long bookId, long commentId) {
        assertThrows(InvalidCommentDeleteException.class, () -> service.delete(bookId, commentId, NOW));
        verifyNoInteractions(repo);
    }

    @Test
    void rejectsMissingCreatedAt() {
        assertThrows(InvalidCommentDeleteException.class, () -> service.delete(1, 2, null));
        verifyNoInteractions(repo);
    }

    @Test
    void rejectsCommentOlderThan24Hours() {
        Instant old = NOW.minus(Duration.ofHours(24)).minusSeconds(1);
        assertThrows(CommentTooOldException.class, () -> service.delete(1, 2, old));
        verifyNoInteractions(repo);
    }

    @Test
    void deletesValidComment() {
        Instant exactlyDayAgo = NOW.minus(Duration.ofHours(24));
        storeComment(exactlyDayAgo);
        service.delete(1, 2, exactlyDayAgo);
        verify(repo).delete(1, 2);
    }

    @Test
    void doesNotTrustForgedCreatedAt() {
        storeComment(NOW.minus(Duration.ofDays(30)));
        assertThrows(CommentTooOldException.class, () -> service.delete(1, 2, NOW));
        verify(repo, never()).delete(anyLong(), anyLong());
    }

    @Test
    void addsTrimmedComment() {
        Comment saved = service.add(1, 7, " Гарна книга ");
        assertEquals("Гарна книга", saved.getText());
        assertEquals("olena", saved.getAuthor());
        assertEquals(NOW, saved.getCreatedAt());
    }

    @Test
    void rejectsInvalidText() {
        assertThrows(InvalidCommentTextException.class, () -> service.add(1, 7, null));
        assertThrows(InvalidCommentTextException.class, () -> service.add(1, 7, "  "));
        assertThrows(InvalidCommentTextException.class, () -> service.add(1, 7, "x".repeat(1001)));
        assertThrows(InvalidCommentTextException.class, () -> service.add(1, 7, "Найкраще КАЗИНО"));
        verifyNoInteractions(repo);
    }

    @Test
    void rejectsCommentForMissingBook() {
        when(books.findById(99)).thenReturn(Optional.empty());
        assertThrows(BookNotFoundException.class, () -> service.add(99, 7, "Текст"));
        verifyNoInteractions(repo);
    }

    private void storeComment(Instant createdAt) {
        when(repo.find(1, 2)).thenReturn(Optional.of(
                new Comment(2L, 1, "Кобзар", 7L, "olena", "Текст", createdAt)));
    }
}
