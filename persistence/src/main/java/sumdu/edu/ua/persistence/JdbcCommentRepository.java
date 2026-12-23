package sumdu.edu.ua.persistence;

import org.springframework.stereotype.Repository;
import sumdu.edu.ua.core.domain.Comment;
import sumdu.edu.ua.core.port.CommentRepositoryPort;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcCommentRepository implements CommentRepositoryPort {

    private static final String SELECT = "SELECT id, book_id, author, text, created_at FROM comments";

    private final DataSource dataSource;

    public JdbcCommentRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public List<Comment> findByBook(long bookId) {
        String sql = SELECT + " WHERE book_id = ? ORDER BY created_at DESC, id DESC";
        try (Connection c = dataSource.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Comment> result = new ArrayList<>();
                while (rs.next()) {
                    result.add(map(rs));
                }
                return result;
            }
        } catch (SQLException e) {
            throw new RepositoryException("Cannot read comments of book " + bookId, e);
        }
    }

    @Override
    public Optional<Comment> find(long bookId, long commentId) {
        String sql = SELECT + " WHERE book_id = ? AND id = ?";
        try (Connection c = dataSource.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, bookId);
            ps.setLong(2, commentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RepositoryException("Cannot read comment " + commentId, e);
        }
    }

    @Override
    public Comment add(Comment comment) {
        String sql = "INSERT INTO comments (book_id, author, text, created_at) VALUES (?, ?, ?, ?)";
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, new String[]{"id"})) {
            ps.setLong(1, comment.getBookId());
            ps.setString(2, comment.getAuthor());
            ps.setString(3, comment.getText());
            ps.setTimestamp(4, Timestamp.from(comment.getCreatedAt()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return new Comment(keys.getLong(1), comment.getBookId(), comment.getAuthor(),
                        comment.getText(), comment.getCreatedAt());
            }
        } catch (SQLException e) {
            throw new RepositoryException("Cannot save comment", e);
        }
    }

    @Override
    public void delete(long bookId, long commentId) {
        String sql = "DELETE FROM comments WHERE book_id = ? AND id = ?";
        try (Connection c = dataSource.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, bookId);
            ps.setLong(2, commentId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RepositoryException("Cannot delete comment " + commentId, e);
        }
    }

    private static Comment map(ResultSet rs) throws SQLException {
        return new Comment(rs.getLong("id"), rs.getLong("book_id"), rs.getString("author"),
                rs.getString("text"), rs.getTimestamp("created_at").toInstant());
    }
}
