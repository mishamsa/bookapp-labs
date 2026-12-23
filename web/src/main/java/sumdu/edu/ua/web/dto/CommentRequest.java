package sumdu.edu.ua.web.dto;

/** Тіло запиту на додавання відгуку. */
public record CommentRequest(long bookId, String author, String text) {
}
