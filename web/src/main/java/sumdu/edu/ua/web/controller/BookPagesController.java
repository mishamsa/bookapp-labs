package sumdu.edu.ua.web.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.core.service.CatalogService;
import sumdu.edu.ua.core.service.CommentService;
import sumdu.edu.ua.core.service.UserService;

/** Сторінки каталогу. Методи повертають імена шаблонів Thymeleaf. */
@Controller
public class BookPagesController {

    private static final Logger log = LoggerFactory.getLogger(BookPagesController.class);

    private final CatalogService catalog;
    private final CommentService comments;
    private final UserService users;

    public BookPagesController(CatalogService catalog, CommentService comments, UserService users) {
        this.catalog = catalog;
        this.comments = comments;
        this.users = users;
    }

    @GetMapping("/books")
    public String list(@RequestParam(defaultValue = "") String q,
                       @RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "${app.default-page-size}") int size,
                       @RequestParam(defaultValue = "id") String sort,
                       Model model) {
        model.addAttribute("books", catalog.search(q, PageRequest.of(page, size, sort)));
        model.addAttribute("q", q);
        model.addAttribute("sort", sort);
        return "books";
    }

    @GetMapping("/books/{id}")
    public String details(@PathVariable long id, Model model) {
        model.addAttribute("book", catalog.get(id));
        model.addAttribute("comments", comments.findByBook(id));
        model.addAttribute("users", users.findAll());
        return "book";
    }

    @PostMapping("/books/delete")
    public String delete(@RequestParam long id) {
        catalog.deleteBook(id);
        log.info("Book deleted: id={}", id);
        return "redirect:/books";
    }
}
