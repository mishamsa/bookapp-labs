package sumdu.edu.ua.core.exception;

/** Текст коментаря порожній, задовгий або містить заборонені слова. */
public class InvalidCommentTextException extends ValidationException {

    public InvalidCommentTextException(String message) {
        super(message);
    }
}
