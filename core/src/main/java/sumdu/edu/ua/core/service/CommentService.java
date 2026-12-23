package sumdu.edu.ua.core.service;

import org.springframework.transaction.annotation.Transactional;
import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.domain.Comment;
import sumdu.edu.ua.core.domain.User;
import sumdu.edu.ua.core.exception.CommentTooOldException;
import sumdu.edu.ua.core.exception.NotFoundException;
import sumdu.edu.ua.core.exception.ValidationException;
import sumdu.edu.ua.core.port.CommentRepositoryPort;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

/** Бізнес-правила для відгуків. */
@Transactional(readOnly = true)
public class CommentService {

    public static final int MAX_TEXT = 1000;
    public static final Duration DELETE_WINDOW = Duration.ofHours(24);

    private final CommentRepositoryPort comments;
    private final CatalogService catalog;
    private final UserService users;
    private final Clock clock;

    public CommentService(CommentRepositoryPort comments, CatalogService catalog, UserService users, Clock clock) {
        this.comments = comments;
        this.catalog = catalog;
        this.users = users;
        this.clock = clock;
    }

    public List<Comment> findByBook(long bookId) {
        return comments.findByBook(bookId);
    }

    public List<Comment> findByUser(long userId) {
        return comments.findByUser(userId);
    }

    @Transactional
    public Comment add(long bookId, long userId, String text) {
        String validText = requireText("text", text, MAX_TEXT);
        Book book = catalog.get(bookId);
        User user = users.get(userId);
        return comments.add(new Comment(null, bookId, book.getTitle(), userId, user.getUsername(),
                validText, clock.instant()));
    }

    /** Видалити відгук можна лише протягом 24 годин після створення. */
    @Transactional
    public void delete(long bookId, long commentId) {
        Comment comment = comments.find(bookId, commentId)
                .orElseThrow(() -> new NotFoundException("Comment " + commentId + " not found"));
        Instant deadline = comment.getCreatedAt().plus(DELETE_WINDOW);
        if (clock.instant().isAfter(deadline)) {
            throw new CommentTooOldException("Comment is older than 24 hours and cannot be deleted");
        }
        comments.delete(bookId, commentId);
    }

    private static String requireText(String field, String value, int max) {
        if (value == null || value.isBlank()) {
            throw new ValidationException(field + " is required");
        }
        String trimmed = value.trim();
        if (trimmed.length() > max) {
            throw new ValidationException(field + " must be at most " + max + " characters");
        }
        return trimmed;
    }
}
