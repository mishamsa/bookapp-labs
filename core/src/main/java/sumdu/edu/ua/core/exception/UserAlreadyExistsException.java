package sumdu.edu.ua.core.exception;

/** Логін або адреса вже зайняті. */
public class UserAlreadyExistsException extends RuntimeException {

    public UserAlreadyExistsException(String message) {
        super(message);
    }
}
