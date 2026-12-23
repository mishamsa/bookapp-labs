package sumdu.edu.ua.persistence.adapter;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.domain.Page;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.core.port.CatalogRepositoryPort;
import sumdu.edu.ua.persistence.entity.BookEntity;
import sumdu.edu.ua.persistence.repository.BookRepository;

import java.util.Locale;
import java.util.Optional;

/** Зв'язує порт каталогу зі Spring Data і перетворює сутності на моделі core. */
@Repository
@Transactional
public class CatalogRepositoryAdapter implements CatalogRepositoryPort {

    private final BookRepository books;

    public CatalogRepositoryAdapter(BookRepository books) {
        this.books = books;
    }

    @Override
    public Page<Book> search(String query, PageRequest request) {
        Sort.Direction direction = request.descending() ? Sort.Direction.DESC : Sort.Direction.ASC;
        Sort sort = Sort.by(direction, request.sortBy()).and(Sort.by("id"));
        var pageable = org.springframework.data.domain.PageRequest.of(request.page(), request.size(), sort);
        var found = books.search("%" + escapeLike(query.toLowerCase(Locale.ROOT)) + "%", pageable);
        return new Page<>(found.map(CatalogRepositoryAdapter::toDomain).getContent(),
                request.page(), request.size(), found.getTotalElements());
    }

    @Override
    public Optional<Book> findById(long id) {
        return books.findById(id).map(CatalogRepositoryAdapter::toDomain);
    }

    @Override
    public Book save(Book book) {
        BookEntity entity = book.getId() == null
                ? new BookEntity()
                : books.findById(book.getId()).orElseThrow();
        entity.setTitle(book.getTitle());
        entity.setAuthor(book.getAuthor());
        entity.setYear(book.getYear());
        return toDomain(books.save(entity));
    }

    @Override
    public void delete(long id) {
        books.deleteById(id);
    }

    private static Book toDomain(BookEntity entity) {
        return new Book(entity.getId(), entity.getTitle(), entity.getAuthor(), entity.getYear());
    }

    private static String escapeLike(String value) {
        return value.replace("!", "!!").replace("%", "!%").replace("_", "!_");
    }
}
