package sumdu.edu.ua.persistence.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import sumdu.edu.ua.persistence.entity.BookEntity;

public interface BookRepository extends JpaRepository<BookEntity, Long> {

    @Query("""
            select b from BookEntity b
            where lower(b.title) like :pattern escape '!' or lower(b.author) like :pattern escape '!'
            """)
    Page<BookEntity> search(@Param("pattern") String pattern, Pageable pageable);
}
