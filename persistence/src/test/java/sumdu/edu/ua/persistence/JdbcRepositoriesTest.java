package sumdu.edu.ua.persistence;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.domain.Comment;
import sumdu.edu.ua.core.domain.Page;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.core.port.CatalogRepositoryPort;
import sumdu.edu.ua.core.port.CommentRepositoryPort;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JdbcRepositoriesTest {

    private CatalogRepositoryPort books;
    private CommentRepositoryPort comments;

    @BeforeEach
    void openFreshDatabase() {
        var dataSource = new DriverManagerDataSource("jdbc:h2:mem:" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1");
        var scripts = new ResourceDatabasePopulator(new ClassPathResource("schema.sql"), new ClassPathResource("data.sql"));
        scripts.setSqlScriptEncoding("UTF-8");
        scripts.execute(dataSource);
        books = new JdbcCatalogRepository(dataSource);
        comments = new JdbcCommentRepository(dataSource);
    }

    @Test
    void searchesByTitleOrAuthorIgnoringCase() {
        Page<Book> page = books.search("іван", PageRequest.of(0, 10, "year"));
        assertEquals(List.of("Захар Беркут", "Тигролови"), page.items().stream().map(Book::getTitle).toList());
    }

    @Test
    void treatsWildcardsAsPlainText() {
        assertEquals(0, books.search("%", PageRequest.of(0, 10, "id")).total());
    }

    @Test
    void returnsRequestedPageInRequestedOrder() {
        Page<Book> page = books.search("", PageRequest.of(1, 5, "year,desc"));
        assertEquals(7, page.total());
        assertEquals(2, page.totalPages());
        assertEquals(List.of(1883, 1840), page.items().stream().map(Book::getYear).toList());
    }

    @Test
    void savesUpdatesAndDeletesBook() {
        Book book = books.save(new Book(null, "Нова", "Автор", 2020));
        books.save(new Book(book.getId(), "Оновлена", "Автор", 2021));
        assertEquals("Оновлена", books.findById(book.getId()).orElseThrow().getTitle());
        books.delete(book.getId());
        assertTrue(books.findById(book.getId()).isEmpty());
    }

    @Test
    void addsFindsAndDeletesComment() {
        Comment saved = comments.add(new Comment(null, 2, "Олена", "Гарна книга", Instant.now()));
        assertEquals(1, comments.findByBook(2).size());
        assertTrue(comments.find(1, saved.getId()).isEmpty(), "comment belongs to another book");
        comments.delete(2, saved.getId());
        assertTrue(comments.find(2, saved.getId()).isEmpty());
    }
}
