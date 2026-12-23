package sumdu.edu.ua.web.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import sumdu.edu.ua.core.service.CommentService;
import sumdu.edu.ua.core.service.UserService;

/** Сторінка з усіма коментарями одного користувача. */
@Controller
public class UserPagesController {

    private final UserService users;
    private final CommentService comments;

    public UserPagesController(UserService users, CommentService comments) {
        this.users = users;
        this.comments = comments;
    }

    @GetMapping("/users/{id}/comments")
    public String userComments(@PathVariable long id, Model model) {
        model.addAttribute("username", users.get(id).getUsername());
        model.addAttribute("comments", comments.findByUser(id));
        return "user-comments";
    }
}
