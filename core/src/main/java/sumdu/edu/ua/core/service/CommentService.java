package sumdu.edu.ua.core.service;

import org.springframework.transaction.annotation.Transactional;
import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.domain.Comment;
import sumdu.edu.ua.core.domain.User;
import sumdu.edu.ua.core.exception.CommentTooOldException;
import sumdu.edu.ua.core.exception.InvalidCommentDeleteException;
import sumdu.edu.ua.core.exception.InvalidCommentTextException;
import sumdu.edu.ua.core.exception.NotFoundException;
import sumdu.edu.ua.core.port.CommentRepositoryPort;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Бізнес-правила для відгуків. */
@Transactional(readOnly = true)
public class CommentService {

    public static final int MAX_TEXT = 1000;
    public static final Set<String> FORBIDDEN_WORDS = Set.of("спам", "казино");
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
        String validText = validateText(text);
        Book book = catalog.get(bookId);
        User user = users.get(userId);
        return comments.add(new Comment(null, bookId, book.getTitle(), userId, user.getUsername(),
                validText, clock.instant()));
    }

    /**
     * Видаляє відгук, якому не більше 24 годин. Параметри перевіряються до звернення до бази.
     * Час створення додатково звіряється зі збереженим, бо значення із запиту можна підробити.
     */
    @Transactional
    public void delete(long bookId, long commentId, Instant createdAt) {
        if (bookId <= 0 || commentId <= 0) {
            throw new InvalidCommentDeleteException("Ідентифікатори книги та коментаря мають бути додатними");
        }
        if (createdAt == null) {
            throw new InvalidCommentDeleteException("Не вказано час створення коментаря");
        }
        requireRecent(createdAt);
        Comment stored = comments.find(bookId, commentId)
                .orElseThrow(() -> new NotFoundException("Коментар не знайдено"));
        requireRecent(stored.getCreatedAt());
        comments.delete(bookId, commentId);
    }

    private void requireRecent(Instant createdAt) {
        if (clock.instant().isAfter(createdAt.plus(DELETE_WINDOW))) {
            throw new CommentTooOldException();
        }
    }

    private static String validateText(String text) {
        if (text == null || text.isBlank()) {
            throw new InvalidCommentTextException("Текст коментаря не може бути порожнім");
        }
        String trimmed = text.trim();
        if (trimmed.length() > MAX_TEXT) {
            throw new InvalidCommentTextException("Текст коментаря довший за " + MAX_TEXT + " символів");
        }
        String lower = trimmed.toLowerCase(Locale.ROOT);
        for (String word : FORBIDDEN_WORDS) {
            if (lower.contains(word)) {
                throw new InvalidCommentTextException("Коментар містить заборонене слово: " + word);
            }
        }
        return trimmed;
    }
}
