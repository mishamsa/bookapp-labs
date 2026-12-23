package sumdu.edu.ua.web;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import sumdu.edu.ua.core.domain.Comment;

/** Додавання та видалення відгуків із форм на сторінці книги. */
@WebServlet({"/comments", "/comments/delete"})
public class CommentsServlet extends BaseServlet {

    private static final Logger log = LoggerFactory.getLogger(CommentsServlet.class);

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) {
        long bookId = parseId("bookId", req.getParameter("bookId"));
        if (req.getServletPath().equals("/comments/delete")) {
            long commentId = parseId("commentId", req.getParameter("commentId"));
            comments.delete(bookId, commentId);
            log.info("Comment deleted: id={}, bookId={}", commentId, bookId);
        } else {
            Comment saved = comments.add(bookId, req.getParameter("author"), req.getParameter("text"));
            log.info("Comment added: id={}, bookId={}, author={}, length={}", saved.getId(), bookId,
                    saved.getAuthor().replaceAll("[\\r\\n]+", " "), saved.getText().length());
        }
        // 303: після POST браузер відкриває сторінку книги методом GET
        resp.setStatus(HttpServletResponse.SC_SEE_OTHER);
        resp.setHeader("Location", req.getContextPath() + "/books/" + bookId);
    }
}
