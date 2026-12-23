package sumdu.edu.ua.web.dto;

import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.domain.Comment;

import java.util.List;

/** Книга разом з її відгуками. */
public record BookDetails(Book book, List<Comment> comments) {
}
