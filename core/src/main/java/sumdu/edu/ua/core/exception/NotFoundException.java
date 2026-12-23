package sumdu.edu.ua.core.exception;

/** Запитаного об'єкта не існує. */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
