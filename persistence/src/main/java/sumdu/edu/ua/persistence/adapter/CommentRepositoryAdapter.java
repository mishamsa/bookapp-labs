package sumdu.edu.ua.persistence.adapter;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import sumdu.edu.ua.core.domain.Comment;
import sumdu.edu.ua.core.port.CommentRepositoryPort;
import sumdu.edu.ua.persistence.entity.CommentEntity;
import sumdu.edu.ua.persistence.repository.BookRepository;
import sumdu.edu.ua.persistence.repository.CommentRepository;
import sumdu.edu.ua.persistence.repository.UserRepository;

import java.util.List;
import java.util.Optional;

/** Зв'язує порт відгуків зі Spring Data. */
@Repository
@Transactional
public class CommentRepositoryAdapter implements CommentRepositoryPort {

    private final CommentRepository comments;
    private final BookRepository books;
    private final UserRepository users;

    public CommentRepositoryAdapter(CommentRepository comments, BookRepository books, UserRepository users) {
        this.comments = comments;
        this.books = books;
        this.users = users;
    }

    @Override
    public List<Comment> findByBook(long bookId) {
        return comments.findByBookIdOrderByCreatedAtDescIdDesc(bookId).stream()
                .map(CommentRepositoryAdapter::toDomain).toList();
    }

    @Override
    public List<Comment> findByUser(long userId) {
        return comments.findByUserIdOrderByCreatedAtDescIdDesc(userId).stream()
                .map(CommentRepositoryAdapter::toDomain).toList();
    }

    @Override
    public Optional<Comment> find(long bookId, long commentId) {
        return comments.findByIdAndBookId(commentId, bookId).map(CommentRepositoryAdapter::toDomain);
    }

    @Override
    public Comment add(Comment comment) {
        CommentEntity entity = new CommentEntity();
        entity.setBook(books.getReferenceById(comment.getBookId()));
        entity.setUser(users.getReferenceById(comment.getUserId()));
        entity.setText(comment.getText());
        entity.setCreatedAt(comment.getCreatedAt());
        return toDomain(comments.save(entity));
    }

    @Override
    public void delete(long bookId, long commentId) {
        comments.findByIdAndBookId(commentId, bookId).ifPresent(comments::delete);
    }

    private static Comment toDomain(CommentEntity entity) {
        return new Comment(entity.getId(), entity.getBook().getId(), entity.getBook().getTitle(),
                entity.getUser().getId(), entity.getUser().getUsername(), entity.getText(), entity.getCreatedAt());
    }
}
