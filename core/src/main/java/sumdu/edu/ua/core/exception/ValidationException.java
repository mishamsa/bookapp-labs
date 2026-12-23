package sumdu.edu.ua.core.exception;

/** Некоректні вхідні дані. */
public class ValidationException extends RuntimeException {

    public ValidationException(String message) {
        super(message);
    }
}
