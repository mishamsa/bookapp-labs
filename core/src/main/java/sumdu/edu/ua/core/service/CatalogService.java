package sumdu.edu.ua.core.service;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.domain.Page;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.core.exception.NotFoundException;
import sumdu.edu.ua.core.exception.ValidationException;
import sumdu.edu.ua.core.port.CatalogRepositoryPort;

/** Робота з каталогом книг. */
@Service
@Transactional(readOnly = true)
public class CatalogService {

    public static final int MAX_LENGTH = 255;
    public static final int MAX_YEAR = 9999;

    private final CatalogRepositoryPort books;

    public CatalogService(CatalogRepositoryPort books) {
        this.books = books;
    }

    public Page<Book> search(String query, PageRequest request) {
        return books.search(query == null ? "" : query.trim(), request);
    }

    public Book get(long id) {
        return books.findById(id)
                .orElseThrow(() -> new NotFoundException("Book " + id + " not found"));
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public Book addBook(Book book) {
        validate(book);
        return books.save(new Book(null, book.getTitle().trim(), book.getAuthor().trim(), book.getYear()));
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public Book updateBook(long id, Book book) {
        validate(book);
        get(id); // 404, якщо книги немає
        return books.save(new Book(id, book.getTitle().trim(), book.getAuthor().trim(), book.getYear()));
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteBook(long id) {
        get(id);
        books.delete(id);
    }

    private static void validate(Book book) {
        requireText("title", book.getTitle());
        requireText("author", book.getAuthor());
        if (book.getYear() < 1 || book.getYear() > MAX_YEAR) {
            throw new ValidationException("year must be between 1 and " + MAX_YEAR);
        }
    }

    private static void requireText(String field, String value) {
        if (value == null || value.isBlank()) {
            throw new ValidationException(field + " is required");
        }
        if (value.trim().length() > MAX_LENGTH) {
            throw new ValidationException(field + " must be at most " + MAX_LENGTH + " characters");
        }
    }
}
