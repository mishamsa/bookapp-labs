package sumdu.edu.ua.web.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import sumdu.edu.ua.core.domain.Comment;
import sumdu.edu.ua.core.service.CommentService;
import sumdu.edu.ua.core.service.UserService;

import java.security.Principal;
import java.time.Instant;

/** Форми відгуків на сторінці книги. */
@Controller
public class CommentsController {

    private static final Logger log = LoggerFactory.getLogger(CommentsController.class);

    private final CommentService comments;
    private final UserService users;

    public CommentsController(CommentService comments, UserService users) {
        this.comments = comments;
        this.users = users;
    }

    @PostMapping("/comments")
    public String add(@RequestParam long bookId, @RequestParam String text, Principal principal) {
        Comment saved = comments.add(bookId, users.getByUsername(principal.getName()).getId(), text);
        log.info("Comment added: id={}, bookId={}", saved.getId(), bookId);
        return "redirect:/books/" + bookId;
    }

    @PostMapping("/comments/delete")
    public String delete(@RequestParam long bookId, @RequestParam long commentId,
                         @RequestParam(required = false) Instant createdAt) {
        comments.delete(bookId, commentId, createdAt);
        log.info("Comment deleted: id={}, bookId={}", commentId, bookId);
        return "redirect:/books/" + bookId;
    }
}
