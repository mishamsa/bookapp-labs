package sumdu.edu.ua.web;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

/** Ті самі дані каталогу у форматі JSON. */
@WebServlet({"/api/books", "/api/books/*"})
public class BooksApiServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String path = req.getPathInfo();
        if (path == null || path.equals("/")) {
            writeJson(resp, HttpServletResponse.SC_OK, catalog.search(param(req, "q", ""), pageRequest(req)));
            return;
        }
        long id = parseId("id", path.substring(1));
        writeJson(resp, HttpServletResponse.SC_OK,
                Map.of("book", catalog.get(id), "comments", comments.findByBook(id)));
    }
}
