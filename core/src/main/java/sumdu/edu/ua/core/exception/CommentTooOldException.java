package sumdu.edu.ua.core.exception;

/** Відгук створено понад 24 години тому, видаляти його не можна. */
public class CommentTooOldException extends RuntimeException {

    public CommentTooOldException(String message) {
        super(message);
    }
}
