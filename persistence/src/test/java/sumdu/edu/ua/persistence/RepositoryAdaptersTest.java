package sumdu.edu.ua.persistence;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;
import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.domain.Comment;
import sumdu.edu.ua.core.domain.Page;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.persistence.adapter.CatalogRepositoryAdapter;
import sumdu.edu.ua.persistence.adapter.CommentRepositoryAdapter;
import sumdu.edu.ua.persistence.adapter.UserRepositoryAdapter;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Схему створює Flyway, а validate перевіряє, що сутності їй відповідають. */
@DataJpaTest(properties = {
        "spring.jpa.hibernate.ddl-auto=validate",
        "spring.flyway.locations=classpath:db/migration,classpath:db/demo"})
@Import({CatalogRepositoryAdapter.class, CommentRepositoryAdapter.class, UserRepositoryAdapter.class})
class RepositoryAdaptersTest {

    @Autowired
    private CatalogRepositoryAdapter books;
    @Autowired
    private CommentRepositoryAdapter comments;
    @Autowired
    private UserRepositoryAdapter users;
    @Autowired
    private TestEntityManager entityManager;

    @Test
    void searchesByTitleOrAuthorIgnoringCase() {
        Page<Book> page = books.search("іван", PageRequest.of(0, 10, "year"));
        assertEquals(List.of("Захар Беркут", "Тигролови"), page.items().stream().map(Book::getTitle).toList());
        assertEquals(0, books.search("%", PageRequest.of(0, 10, "id")).total());
    }

    @Test
    void returnsRequestedPageInRequestedOrder() {
        Page<Book> page = books.search("", PageRequest.of(1, 5, "year,desc"));
        assertEquals(7, page.total());
        assertEquals(List.of(1883, 1840), page.items().stream().map(Book::getYear).toList());
    }

    @Test
    void deletesBookTogetherWithComments() {
        Book book = books.save(new Book(null, "Нова", "Автор", 2020));
        comments.add(new Comment(null, book.getId(), null, 2L, null, "Текст", Instant.now()));
        flush();
        assertEquals(1, comments.findByBook(book.getId()).size());
        books.delete(book.getId());
        flush();
        assertTrue(books.findById(book.getId()).isEmpty());
        assertTrue(comments.findByBook(book.getId()).isEmpty());
    }

    @Test
    void findsCommentsOfOneUserWithBookTitles() {
        assertEquals("olena", users.findById(2).orElseThrow().getUsername());
        assertEquals(List.of("Кобзар", "Clean Code"),
                comments.findByUser(2).stream().map(Comment::getBookTitle).toList());
    }

    private void flush() {
        entityManager.flush();
        entityManager.clear();
    }
}
