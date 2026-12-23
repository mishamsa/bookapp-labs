package sumdu.edu.ua.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import sumdu.edu.ua.core.exception.BookNotFoundException;
import sumdu.edu.ua.core.exception.CommentTooOldException;
import sumdu.edu.ua.core.exception.InvalidCommentDeleteException;
import sumdu.edu.ua.core.service.CommentService;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Перевіряє, що винятки з core стають HTTP-відповідями. Сервіс замінено мок-об'єктом. */
@SpringBootTest(classes = AppInit.class, properties = "spring.datasource.url=jdbc:h2:mem:delete")
@AutoConfigureMockMvc
@WithMockUser(username = "admin", roles = "ADMIN")
class CommentDeleteExceptionIT {

    @Autowired
    private MockMvc mockMvc;
    @MockBean
    private CommentService commentService;

    @Test
    void tooOldCommentBecomes400() throws Exception {
        serviceThrows(new CommentTooOldException());
        delete().andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("Коментар створено більше ніж 24 години тому і не може бути видалений"));
    }

    @Test
    void invalidRequestBecomes400() throws Exception {
        serviceThrows(new InvalidCommentDeleteException("Не вказано час створення коментаря"));
        delete().andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Не вказано час створення коментаря"));
    }

    @Test
    void missingBookBecomes404() throws Exception {
        serviceThrows(new BookNotFoundException(1));
        delete().andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Книгу з id 1 не знайдено"));
    }

    @Test
    void successfulDeleteReturnsToBook() throws Exception {
        delete().andExpect(redirectedUrl("/books/1"));
    }

    private void serviceThrows(RuntimeException e) {
        doThrow(e).when(commentService).delete(eq(1L), eq(2L), any(Instant.class));
    }

    private ResultActions delete() throws Exception {
        return mockMvc.perform(post("/comments/delete").with(csrf())
                .param("bookId", "1")
                .param("commentId", "2")
                .param("createdAt", "2024-01-01T00:00:00Z"));
    }
}
