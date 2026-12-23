package sumdu.edu.ua.core.domain;

import java.time.Instant;

/** Відгук на книгу. */
public class Comment {

    private Long id;
    private long bookId;
    private String bookTitle;
    private Long userId;
    private String author;
    private String text;
    private Instant createdAt;

    public Comment() {
    }

    public Comment(Long id, long bookId, String bookTitle, Long userId, String author, String text, Instant createdAt) {
        this.id = id;
        this.bookId = bookId;
        this.bookTitle = bookTitle;
        this.userId = userId;
        this.author = author;
        this.text = text;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public long getBookId() { return bookId; }
    public void setBookId(long bookId) { this.bookId = bookId; }

    public String getBookTitle() { return bookTitle; }
    public void setBookTitle(String bookTitle) { this.bookTitle = bookTitle; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    /** Логін автора відгуку. */
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
