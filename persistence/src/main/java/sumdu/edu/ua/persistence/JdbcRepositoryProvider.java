package sumdu.edu.ua.persistence;

import org.h2.jdbcx.JdbcDataSource;
import sumdu.edu.ua.core.port.CatalogRepositoryPort;
import sumdu.edu.ua.core.port.CommentRepositoryPort;
import sumdu.edu.ua.core.port.RepositoryProvider;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/** Створює схему H2 і репозиторії. Підключається через META-INF/services. */
public class JdbcRepositoryProvider implements RepositoryProvider {

    public static final String DB_URL = "jdbc:h2:file:./data/books;AUTO_SERVER=TRUE";

    private final DataSource dataSource;

    /** Конструктор без параметрів потрібен для ServiceLoader. */
    public JdbcRepositoryProvider() {
        this(DB_URL);
    }

    public JdbcRepositoryProvider(String url) {
        JdbcDataSource h2 = new JdbcDataSource();
        h2.setURL(url);
        h2.setUser("sa");
        h2.setPassword("");
        dataSource = h2;
        initSchema();
    }

    @Override
    public CatalogRepositoryPort catalog() {
        return new JdbcCatalogRepository(dataSource);
    }

    @Override
    public CommentRepositoryPort comments() {
        return new JdbcCommentRepository(dataSource);
    }

    private void initSchema() {
        try (Connection c = dataSource.getConnection(); Statement st = c.createStatement()) {
            st.execute(resource("/schema.sql"));
            boolean empty;
            try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM books")) {
                rs.next();
                empty = rs.getLong(1) == 0;
            }
            if (empty) {
                st.execute(resource("/data.sql"));
            }
        } catch (SQLException | IOException e) {
            throw new RepositoryException("Cannot initialise database", e);
        }
    }

    private static String resource(String name) throws IOException {
        try (InputStream in = JdbcRepositoryProvider.class.getResourceAsStream(name)) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
