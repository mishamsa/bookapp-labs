package sumdu.edu.ua.core.exception;

/** Книги з таким id немає. */
public class BookNotFoundException extends NotFoundException {

    public BookNotFoundException(long id) {
        super("Книгу з id " + id + " не знайдено");
    }
}
