package sumdu.edu.ua.web.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.support.RequestContextUtils;
import sumdu.edu.ua.core.exception.InvalidCommentTextException;
import sumdu.edu.ua.core.exception.NotFoundException;
import sumdu.edu.ua.core.exception.ValidationException;

import java.util.Map;

/** Помилки HTML-сторінок: показує шаблон error-page мовою користувача. */
@ControllerAdvice
@Order(2)
public class PageExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(PageExceptionHandler.class);

    @ExceptionHandler(Exception.class)
    public ModelAndView handle(Exception e, HttpServletRequest request) {
        HttpStatus status = statusOf(e);
        if (status.is5xxServerError()) {
            log.error("{} {} -> {}", request.getMethod(), request.getRequestURI(), status.value(), e);
        } else {
            log.warn("{} {} -> {}: {}", request.getMethod(), request.getRequestURI(), status.value(), e.getMessage());
        }
        return new ModelAndView("error-page", Map.of("code", status.value()), status);
    }

    /** Невдалий текст відгуку: повертає на сторінку книги й показує там причину. */
    @ExceptionHandler(InvalidCommentTextException.class)
    public String invalidText(InvalidCommentTextException e, HttpServletRequest request) {
        long bookId = Long.parseLong(request.getParameter("bookId"));
        log.warn("Comment rejected: {}", e.getMessage());
        RequestContextUtils.getOutputFlashMap(request).put("commentError", e.getMessage());
        return "redirect:/books/" + bookId;
    }

    private static HttpStatus statusOf(Exception e) {
        if (e instanceof ErrorResponse response) {
            return HttpStatus.valueOf(response.getStatusCode().value());
        }
        if (e instanceof NotFoundException) {
            return HttpStatus.NOT_FOUND;
        }
        if (e instanceof AccessDeniedException) {
            return HttpStatus.FORBIDDEN;
        }
        if (e instanceof ValidationException || e instanceof MethodArgumentTypeMismatchException) {
            return HttpStatus.BAD_REQUEST;
        }
        return HttpStatus.INTERNAL_SERVER_ERROR;
    }
}
