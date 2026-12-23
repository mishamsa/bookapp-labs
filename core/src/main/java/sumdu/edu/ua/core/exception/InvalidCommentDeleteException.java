package sumdu.edu.ua.core.exception;

/** Некоректні параметри видалення коментаря. */
public class InvalidCommentDeleteException extends ValidationException {

    public InvalidCommentDeleteException(String message) {
        super(message);
    }
}
