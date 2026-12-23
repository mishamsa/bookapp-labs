package sumdu.edu.ua.web;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.domain.Page;
import sumdu.edu.ua.core.domain.PageRequest;

import java.io.IOException;

/** HTML-сторінки: список книг і окрема книга. */
@WebServlet({"/books", "/books/*"})
public class BooksServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String path = req.getPathInfo();
        String html;
        if (path == null || path.equals("/")) {
            String query = param(req, "q", "");
            PageRequest request = pageRequest(req);
            Page<Book> page = catalog.search(query, request);
            html = BookPages.list(req.getContextPath(), query, request, page);
        } else {
            long id = parseId("id", path.substring(1));
            html = BookPages.details(req.getContextPath(), catalog.get(id), comments.findByBook(id));
        }
        resp.setContentType("text/html");
        resp.setCharacterEncoding("UTF-8");
        resp.getWriter().write(html);
    }
}
