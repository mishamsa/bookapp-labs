package sumdu.edu.ua.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.core.exception.CommentTooOldException;
import sumdu.edu.ua.core.exception.NotFoundException;
import sumdu.edu.ua.core.exception.ValidationException;
import sumdu.edu.ua.core.service.CatalogService;
import sumdu.edu.ua.core.service.CommentService;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/** Спільна частина сервлетів: сервіси, розбір параметрів, єдиний формат помилок. */
public abstract class BaseServlet extends HttpServlet {

    private static final Logger log = LoggerFactory.getLogger(BaseServlet.class);
    private static final ObjectMapper MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    protected CatalogService catalog;
    protected CommentService comments;

    @Override
    public void init() {
        catalog = (CatalogService) getServletContext().getAttribute(CatalogService.class.getName());
        comments = (CommentService) getServletContext().getAttribute(CommentService.class.getName());
    }

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        try {
            super.service(req, resp);
        } catch (ValidationException e) {
            clientError(req, resp, HttpServletResponse.SC_BAD_REQUEST, "Bad Request", e);
        } catch (NotFoundException e) {
            clientError(req, resp, HttpServletResponse.SC_NOT_FOUND, "Not Found", e);
        } catch (CommentTooOldException e) {
            clientError(req, resp, HttpServletResponse.SC_CONFLICT, "Conflict", e);
        } catch (RuntimeException e) {
            log.error("{} {} -> 500", req.getMethod(), req.getRequestURI(), e);
            // Деталі збою лишаються в лозі, клієнт їх не бачить
            writeError(req, resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Internal Server Error", "Unexpected server error");
        }
    }

    protected void writeJson(HttpServletResponse resp, int status, Object body) throws IOException {
        resp.setStatus(status);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        MAPPER.writeValue(resp.getWriter(), body);
    }

    protected static PageRequest pageRequest(HttpServletRequest req) {
        return PageRequest.of(
                intParam(req, "page", 0),
                intParam(req, "size", 5),
                param(req, "sort", "id"));
    }

    protected static String param(HttpServletRequest req, String name, String defaultValue) {
        String value = req.getParameter(name);
        return value == null || value.isBlank() ? defaultValue : value;
    }

    protected static long parseId(String name, String value) {
        try {
            long id = Long.parseLong(value);
            if (id > 0) {
                return id;
            }
        } catch (NumberFormatException e) {
            // нижче повертаємо спільне повідомлення
        }
        throw new ValidationException(name + " must be a positive integer");
    }

    private static int intParam(HttpServletRequest req, String name, int defaultValue) {
        String value = param(req, name, null);
        if (value == null) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new ValidationException(name + " must be an integer");
        }
    }

    private void clientError(HttpServletRequest req, HttpServletResponse resp, int status,
                             String error, RuntimeException e) throws IOException {
        log.warn("{} {} -> {}: {}", req.getMethod(), req.getRequestURI(), status, e.getMessage());
        writeError(req, resp, status, error, e.getMessage());
    }

    private void writeError(HttpServletRequest req, HttpServletResponse resp, int status,
                            String error, String message) throws IOException {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", status);
        body.put("error", error);
        body.put("message", message);
        body.put("path", req.getRequestURI());
        writeJson(resp, status, body);
    }
}
