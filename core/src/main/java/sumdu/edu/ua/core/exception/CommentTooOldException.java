package sumdu.edu.ua.core.exception;

/** Коментар старший за 24 години, видаляти його не можна. */
public class CommentTooOldException extends RuntimeException {

    public CommentTooOldException() {
        super("Коментар створено більше ніж 24 години тому і не може бути видалений");
    }
}
