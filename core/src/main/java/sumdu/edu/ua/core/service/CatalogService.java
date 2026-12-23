package sumdu.edu.ua.core.service;

import org.springframework.stereotype.Service;
import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.domain.Page;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.core.exception.NotFoundException;
import sumdu.edu.ua.core.port.CatalogRepositoryPort;

/** Робота з каталогом книг. */
@Service
public class CatalogService {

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
}
