package sumdu.edu.ua.web.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.exception.ValidationException;
import sumdu.edu.ua.core.service.CatalogService;
import sumdu.edu.ua.web.mail.MailService;

import java.time.Year;

/** Форма додавання та редагування книги. */
@Controller
public class BookFormController {

    private static final Logger log = LoggerFactory.getLogger(BookFormController.class);

    private final CatalogService catalog;
    private final MailService mailService;

    public BookFormController(CatalogService catalog, MailService mailService) {
        this.catalog = catalog;
        this.mailService = mailService;
    }

    /** Форма може заповнити лише ці поля, id із запиту ігнорується. */
    @InitBinder("book")
    void allowOnlyFormFields(WebDataBinder binder) {
        binder.setAllowedFields("title", "author", "year");
    }

    @GetMapping("/books/add")
    public String form(Model model) {
        model.addAttribute("book", new Book(null, "", "", Year.now().getValue()));
        return "book-form";
    }

    @GetMapping("/books/{id}/edit")
    public String editForm(@PathVariable long id, Model model) {
        model.addAttribute("book", catalog.get(id));
        model.addAttribute("editId", id);
        return "book-form";
    }

    @PostMapping("/books/{id}/edit")
    public String edit(@PathVariable long id, @ModelAttribute("book") Book book, BindingResult result, Model model) {
        model.addAttribute("editId", id);
        if (result.hasErrors()) {
            return "book-form";
        }
        try {
            catalog.updateBook(id, book);
            log.info("Book updated: id={}", id);
        } catch (ValidationException e) {
            log.warn("Book rejected: {}", e.getMessage());
            result.reject("form.invalid");
            return "book-form";
        }
        return "redirect:/books/" + id;
    }

    @PostMapping("/books/add")
    public String add(@ModelAttribute("book") Book book, BindingResult result) {
        if (result.hasErrors()) {
            return "book-form";
        }
        try {
            Book saved = catalog.addBook(book);
            log.info("Book added: id={}", saved.getId());
            mailService.sendNewBookEmail(saved);
        } catch (ValidationException e) {
            log.warn("Book rejected: {}", e.getMessage());
            result.reject("form.invalid");
            return "book-form";
        }
        return "redirect:/books?sort=id,desc";
    }
}
