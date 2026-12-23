package sumdu.edu.ua.web.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.domain.Page;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.core.service.CatalogService;
import sumdu.edu.ua.core.service.CommentService;
import sumdu.edu.ua.web.dto.BookDetails;

/** Операції з каталогом книг у форматі JSON. */
@RestController
@RequestMapping("/api/books")
public class BooksApiController {

    private static final Logger log = LoggerFactory.getLogger(BooksApiController.class);

    private final CatalogService catalog;
    private final CommentService comments;

    public BooksApiController(CatalogService catalog, CommentService comments) {
        this.catalog = catalog;
        this.comments = comments;
    }

    @GetMapping
    public Page<Book> list(@RequestParam(defaultValue = "") String q,
                           @RequestParam(defaultValue = "0") int page,
                           @RequestParam(defaultValue = "${app.default-page-size}") int size,
                           @RequestParam(defaultValue = "id") String sort) {
        return catalog.search(q, PageRequest.of(page, size, sort));
    }

    @GetMapping("/{id}")
    public BookDetails get(@PathVariable long id) {
        return new BookDetails(catalog.get(id), comments.findByBook(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Book add(@RequestBody Book book) {
        Book saved = catalog.addBook(book);
        log.info("Book added: id={}", saved.getId());
        return saved;
    }

    @PutMapping("/{id}")
    public Book update(@PathVariable long id, @RequestBody Book book) {
        Book saved = catalog.updateBook(id, book);
        log.info("Book updated: id={}", id);
        return saved;
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        catalog.deleteBook(id);
        log.info("Book deleted: id={}", id);
    }
}
