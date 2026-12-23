package sumdu.edu.ua.persistence;

/** Збій бази даних. */
public class RepositoryException extends RuntimeException {

    public RepositoryException(String message, Throwable cause) {
        super(message, cause);
    }
}
