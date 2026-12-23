package sumdu.edu.ua.web;

import io.javalin.Javalin;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.domain.Comment;
import sumdu.edu.ua.core.domain.Page;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.core.port.CatalogRepositoryPort;
import sumdu.edu.ua.core.port.CommentRepositoryPort;
import sumdu.edu.ua.core.port.RepositoryProvider;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JavalinBookAppTest {

    private final HttpClient client = HttpClient.newHttpClient();
    private Javalin app;

    @BeforeEach
    void start() {
        app = new JavalinBookApp(new FakeRepositories()).create().start(0);
    }

    @AfterEach
    void stop() {
        app.stop();
    }

    @Test
    void returnsBookAsJson() throws Exception {
        HttpResponse<String> response = send("GET", "/api/books/1", null);
        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("\"title\":\"Кобзар\""));
    }

    @Test
    void createsAndDeletesComment() throws Exception {
        assertEquals(201, send("POST", "/api/books/1/comments", "{\"author\":\"A\",\"text\":\"T\"}").statusCode());
        assertEquals(204, send("DELETE", "/api/books/1/comments/10", null).statusCode());
    }

    @Test
    void mapsErrorsToStatusCodes() throws Exception {
        assertEquals(400, send("GET", "/api/books/abc", null).statusCode());
        assertEquals(400, send("GET", "/api/books?size=0", null).statusCode());
        assertEquals(400, send("POST", "/api/books/1/comments", "{broken").statusCode());
        assertEquals(400, send("POST", "/api/books/1/comments", "{\"author\":\"\"}").statusCode());
        assertEquals(404, send("GET", "/api/books/99", null).statusCode());
        assertEquals(409, send("DELETE", "/api/books/1/comments/11", null).statusCode());
        HttpResponse<String> failure = send("GET", "/api/books", null);
        assertEquals(500, failure.statusCode());
        assertTrue(failure.body().contains("Unexpected server error"));
    }

    private HttpResponse<String> send(String method, String path, String body) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + app.port() + path))
                .method(method, body == null
                        ? HttpRequest.BodyPublishers.noBody()
                        : HttpRequest.BodyPublishers.ofString(body))
                .build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    /** Відгук 10 щойно створено, відгук 11 старий; пошук імітує збій бази. */
    private static class FakeRepositories implements RepositoryProvider, CatalogRepositoryPort, CommentRepositoryPort {

        public CatalogRepositoryPort catalog() {
            return this;
        }

        public CommentRepositoryPort comments() {
            return this;
        }

        public Page<Book> search(String query, PageRequest request) {
            throw new IllegalStateException("database is down");
        }

        public Optional<Book> findById(long id) {
            return id == 1 ? Optional.of(new Book(1L, "Кобзар", "Тарас Шевченко", 1840)) : Optional.empty();
        }

        public List<Comment> findByBook(long bookId) {
            return List.of();
        }

        public Optional<Comment> find(long bookId, long commentId) {
            Instant createdAt = commentId == 10 ? Instant.now() : Instant.EPOCH;
            return Optional.of(new Comment(commentId, bookId, "A", "T", createdAt));
        }

        public Comment add(Comment comment) {
            comment.setId(10L);
            return comment;
        }

        public void delete(long bookId, long commentId) {
        }
    }
}
