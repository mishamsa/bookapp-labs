package sumdu.edu.ua.web;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import io.javalin.Javalin;
import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import io.javalin.json.JavalinJackson;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import sumdu.edu.ua.core.domain.Comment;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.core.exception.CommentTooOldException;
import sumdu.edu.ua.core.exception.NotFoundException;
import sumdu.edu.ua.core.exception.ValidationException;
import sumdu.edu.ua.core.port.RepositoryProvider;
import sumdu.edu.ua.core.service.CatalogService;
import sumdu.edu.ua.core.service.CommentService;

import java.time.Clock;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.ServiceLoader;

/** REST API каталогу на Javalin. */
public class JavalinBookApp {

    private static final Logger log = LoggerFactory.getLogger(JavalinBookApp.class);

    private final CatalogService catalog;
    private final CommentService comments;

    public JavalinBookApp(RepositoryProvider repositories) {
        this.catalog = new CatalogService(repositories.catalog());
        this.comments = new CommentService(repositories.comments(), catalog, Clock.systemUTC());
    }

    public static void main(String[] args) {
        RepositoryProvider repositories = ServiceLoader.load(RepositoryProvider.class)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No RepositoryProvider on the classpath"));
        new JavalinBookApp(repositories).create().start(8080);
    }

    /** Налаштовує застосунок, але не запускає його: так зручніше тестувати. */
    public Javalin create() {
        ObjectMapper mapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        Javalin app = Javalin.create(config -> config.jsonMapper(new JavalinJackson(mapper, false)));

        app.before(ctx -> log.info("Request: {} {}", ctx.method(), ctx.path()));

        app.get("/api/books", this::listBooks);
        app.get("/api/books/{id}", ctx -> ctx.json(catalog.get(pathId(ctx, "id"))));
        app.get("/api/books/{id}/comments", this::listComments);
        app.post("/api/books/{id}/comments", this::addComment);
        app.delete("/api/books/{id}/comments/{commentId}", this::deleteComment);

        app.exception(ValidationException.class, (e, ctx) -> clientError(ctx, HttpStatus.BAD_REQUEST, e.getMessage()));
        app.exception(io.javalin.validation.ValidationException.class,
                (e, ctx) -> clientError(ctx, HttpStatus.BAD_REQUEST, "Invalid parameter: " + e.getErrors().keySet()));
        app.exception(JsonProcessingException.class,
                (e, ctx) -> clientError(ctx, HttpStatus.BAD_REQUEST, "Malformed JSON"));
        app.exception(NotFoundException.class, (e, ctx) -> clientError(ctx, HttpStatus.NOT_FOUND, e.getMessage()));
        app.exception(CommentTooOldException.class, (e, ctx) -> clientError(ctx, HttpStatus.CONFLICT, e.getMessage()));
        app.exception(Exception.class, (e, ctx) -> {
            log.error("{} {} -> 500", ctx.method(), ctx.path(), e);
            writeError(ctx, HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected server error");
        });
        return app;
    }

    private void listBooks(Context ctx) {
        String query = ctx.queryParam("q");
        int page = ctx.queryParamAsClass("page", Integer.class).getOrDefault(0);
        int size = ctx.queryParamAsClass("size", Integer.class).getOrDefault(5);
        String sort = ctx.queryParamAsClass("sort", String.class).getOrDefault("id");
        ctx.json(catalog.search(query, PageRequest.of(page, size, sort)));
    }

    private void listComments(Context ctx) {
        long bookId = pathId(ctx, "id");
        catalog.get(bookId); // 404, якщо книги немає
        ctx.json(comments.findByBook(bookId));
    }

    private void addComment(Context ctx) {
        CommentRequest body = ctx.bodyAsClass(CommentRequest.class);
        Comment saved = comments.add(pathId(ctx, "id"), body.author(), body.text());
        log.info("Comment added: id={}, bookId={}, length={}",
                saved.getId(), saved.getBookId(), saved.getText().length());
        ctx.status(HttpStatus.CREATED).json(saved);
    }

    private void deleteComment(Context ctx) {
        long bookId = pathId(ctx, "id");
        long commentId = pathId(ctx, "commentId");
        comments.delete(bookId, commentId);
        log.info("Comment deleted: id={}, bookId={}", commentId, bookId);
        ctx.status(HttpStatus.NO_CONTENT);
    }

    private static long pathId(Context ctx, String name) {
        long id = ctx.pathParamAsClass(name, Long.class).get();
        if (id <= 0) {
            throw new ValidationException(name + " must be a positive integer");
        }
        return id;
    }

    private static void clientError(Context ctx, HttpStatus status, String message) {
        log.warn("{} {} -> {}: {}", ctx.method(), ctx.path(), status.getCode(), message);
        writeError(ctx, status, message);
    }

    private static void writeError(Context ctx, HttpStatus status, String message) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", status.getCode());
        body.put("error", status.getMessage());
        body.put("message", message);
        body.put("path", ctx.path());
        ctx.status(status).json(body);
    }

    /** Тіло запиту на додавання відгуку. */
    public record CommentRequest(String author, String text) {
    }
}
