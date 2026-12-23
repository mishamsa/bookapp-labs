package sumdu.edu.ua.core.service;

import sumdu.edu.ua.core.domain.Comment;
import sumdu.edu.ua.core.exception.CommentTooOldException;
import sumdu.edu.ua.core.exception.NotFoundException;
import sumdu.edu.ua.core.exception.ValidationException;
import sumdu.edu.ua.core.port.CommentRepositoryPort;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

/** Бізнес-правила для відгуків. */
public class CommentService {

    public static final int MAX_AUTHOR = 64;
    public static final int MAX_TEXT = 1000;
    public static final Duration DELETE_WINDOW = Duration.ofHours(24);

    private final CommentRepositoryPort comments;
    private final CatalogService catalog;
    private final Clock clock;

    public CommentService(CommentRepositoryPort comments, CatalogService catalog, Clock clock) {
        this.comments = comments;
        this.catalog = catalog;
        this.clock = clock;
    }

    public List<Comment> findByBook(long bookId) {
        return comments.findByBook(bookId);
    }

    public Comment add(long bookId, String author, String text) {
        String validAuthor = requireText("author", author, MAX_AUTHOR);
        String validText = requireText("text", text, MAX_TEXT);
        catalog.get(bookId); // 404, якщо книги немає
        return comments.add(new Comment(null, bookId, validAuthor, validText, clock.instant()));
    }

    /** Видалити відгук можна лише протягом 24 годин після створення. */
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
