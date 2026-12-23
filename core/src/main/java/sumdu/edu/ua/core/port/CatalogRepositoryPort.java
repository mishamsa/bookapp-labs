package sumdu.edu.ua.core.port;

import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.domain.Page;
import sumdu.edu.ua.core.domain.PageRequest;

import java.util.Optional;

/** Порт доступу до каталогу книг. */
public interface CatalogRepositoryPort {

    /** Шукає за частиною назви або автора; порожній query повертає всі книги. */
    Page<Book> search(String query, PageRequest request);

    Optional<Book> findById(long id);
}
