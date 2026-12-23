package sumdu.edu.ua.web.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import sumdu.edu.ua.core.domain.Comment;
import sumdu.edu.ua.core.service.CommentService;
import sumdu.edu.ua.core.service.UserService;
import sumdu.edu.ua.web.dto.CommentRequest;

import java.security.Principal;
import java.time.Instant;

/** Додавання та видалення відгуків. */
@RestController
public class CommentsApiController {

    private static final Logger log = LoggerFactory.getLogger(CommentsApiController.class);

    private final CommentService comments;
    private final UserService users;

    public CommentsApiController(CommentService comments, UserService users) {
        this.comments = comments;
        this.users = users;
    }

    @PostMapping("/api/comments")
    @ResponseStatus(HttpStatus.CREATED)
    public Comment add(@RequestBody CommentRequest request, Principal principal) {
        Comment saved = comments.add(request.bookId(), users.getByUsername(principal.getName()).getId(), request.text());
        log.info("Comment added: id={}, bookId={}, length={}",
                saved.getId(), saved.getBookId(), saved.getText().length());
        return saved;
    }

    @DeleteMapping("/api/books/{bookId}/comments/{commentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long bookId, @PathVariable long commentId,
                       @RequestParam(required = false) Instant createdAt) {
        comments.delete(bookId, commentId, createdAt);
        log.info("Comment deleted: id={}, bookId={}", commentId, bookId);
    }
}
