package sumdu.edu.ua.persistence;

import org.springframework.stereotype.Repository;
import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.domain.Page;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.core.port.CatalogRepositoryPort;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcCatalogRepository implements CatalogRepositoryPort {

    private static final String WHERE = " WHERE LOWER(title) LIKE ? OR LOWER(author) LIKE ?";

    private final DataSource dataSource;

    public JdbcCatalogRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public Page<Book> search(String query, PageRequest request) {
        String pattern = "%" + escapeLike(query.toLowerCase()) + "%";
        // Назва стовпця береться зі switch, а не з запиту користувача
        String order = switch (request.sortBy()) {
            case "title" -> "title";
            case "author" -> "author";
            case "year" -> "pub_year";
            default -> "id";
        };
        String direction = request.descending() ? " DESC" : " ASC";
        String sql = "SELECT id, title, author, pub_year FROM books" + WHERE
                + " ORDER BY " + order + direction + ", id LIMIT ? OFFSET ?";

        try (Connection c = dataSource.getConnection()) {
            long total;
            try (PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM books" + WHERE)) {
                ps.setString(1, pattern);
                ps.setString(2, pattern);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    total = rs.getLong(1);
                }
            }
            List<Book> items = new ArrayList<>();
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, pattern);
                ps.setString(2, pattern);
                ps.setInt(3, request.size());
                ps.setLong(4, (long) request.page() * request.size());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        items.add(map(rs));
                    }
                }
            }
            return new Page<>(items, request.page(), request.size(), total);
        } catch (SQLException e) {
            throw new RepositoryException("Cannot search books", e);
        }
    }

    @Override
    public Optional<Book> findById(long id) {
        String sql = "SELECT id, title, author, pub_year FROM books WHERE id = ?";
        try (Connection c = dataSource.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RepositoryException("Cannot read book " + id, e);
        }
    }

    @Override
    public Book save(Book book) {
        return book.getId() == null ? insert(book) : update(book);
    }

    @Override
    public void delete(long id) {
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM books WHERE id = ?")) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RepositoryException("Cannot delete book " + id, e);
        }
    }

    private Book insert(Book book) {
        String sql = "INSERT INTO books (title, author, pub_year) VALUES (?, ?, ?)";
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, new String[]{"id"})) {
            fill(ps, book);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return new Book(keys.getLong(1), book.getTitle(), book.getAuthor(), book.getYear());
            }
        } catch (SQLException e) {
            throw new RepositoryException("Cannot save book", e);
        }
    }

    private Book update(Book book) {
        String sql = "UPDATE books SET title = ?, author = ?, pub_year = ? WHERE id = ?";
        try (Connection c = dataSource.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            fill(ps, book);
            ps.setLong(4, book.getId());
            ps.executeUpdate();
            return book;
        } catch (SQLException e) {
            throw new RepositoryException("Cannot update book " + book.getId(), e);
        }
    }

    private static void fill(PreparedStatement ps, Book book) throws SQLException {
        ps.setString(1, book.getTitle());
        ps.setString(2, book.getAuthor());
        ps.setInt(3, book.getYear());
    }

    private static Book map(ResultSet rs) throws SQLException {
        return new Book(rs.getLong("id"), rs.getString("title"), rs.getString("author"), rs.getInt("pub_year"));
    }

    private static String escapeLike(String value) {
        return value.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
