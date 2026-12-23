package sumdu.edu.ua.web.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import sumdu.edu.ua.core.exception.BookNotFoundException;
import sumdu.edu.ua.core.exception.CommentTooOldException;
import sumdu.edu.ua.core.exception.InvalidCommentDeleteException;
import sumdu.edu.ua.web.dto.ApiError;

/**
 * Перетворює винятки core на JSON {"error": "..."}. Діє для REST-контролерів
 * і CommentsController; решта сторінок показує помилки у HTML.
 */
@RestControllerAdvice(annotations = RestController.class, assignableTypes = CommentsController.class)
@Order(0)
public class GlobalApiExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalApiExceptionHandler.class);

    @ExceptionHandler(InvalidCommentDeleteException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiError invalidDelete(InvalidCommentDeleteException e) {
        log.warn("Invalid delete request: {}", e.getMessage());
        return new ApiError(e.getMessage());
    }

    @ExceptionHandler(CommentTooOldException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiError tooOld(CommentTooOldException e) {
        log.info("Delete refused: {}", e.getMessage());
        return new ApiError(e.getMessage());
    }

    @ExceptionHandler(BookNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiError bookNotFound(BookNotFoundException e) {
        log.warn("Book not found: {}", e.getMessage());
        return new ApiError(e.getMessage());
    }
}
