package sumdu.edu.ua.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import sumdu.edu.ua.core.port.UserRepositoryPort;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.logout;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {"spring.datasource.url=jdbc:h2:mem:security", "app.registration.confirm-email=true",
        "spring.mail.host=localhost", "spring.mail.port=1"})
@AutoConfigureMockMvc
class SecurityTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private UserRepositoryPort users;

    @Test
    void sendsGuestToLoginPageAndRejectsApiCalls() throws Exception {
        mvc.perform(get("/books")).andExpect(redirectedUrlPattern("**/login"));
        mvc.perform(get("/api/books")).andExpect(status().isUnauthorized());
        mvc.perform(get("/login")).andExpect(status().isOk());
        mvc.perform(get("/actuator/health")).andExpect(status().isOk());
    }

    @Test
    void apiRequiresAdminRole() throws Exception {
        mvc.perform(get("/api/books").with(httpBasic("olena", "olena123"))).andExpect(status().isForbidden());
        mvc.perform(get("/api/books").with(httpBasic("admin", "admin123"))).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "olena")
    void userReadsAndCommentsButCannotManageBooks() throws Exception {
        mvc.perform(get("/books/1"))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("/books/delete"))));
        mvc.perform(post("/comments").with(csrf()).param("bookId", "1").param("text", "Гарно"))
                .andExpect(redirectedUrl("/books/1"));
        mvc.perform(get("/books/add")).andExpect(status().isForbidden());
        mvc.perform(get("/books/1/edit")).andExpect(status().isForbidden());
        mvc.perform(post("/books/delete").with(csrf()).param("id", "1")).andExpect(status().isForbidden());
        mvc.perform(post("/comments/delete").with(csrf()).param("bookId", "1").param("commentId", "1"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void adminSeesManagementButtonsAndEditsBook() throws Exception {
        mvc.perform(get("/books/1")).andExpect(content().string(containsString("/books/delete")));
        mvc.perform(post("/books/2/edit").with(csrf()).param("title", "Захар Беркут").param("author", "Іван Франко")
                .param("year", "1882")).andExpect(redirectedUrl("/books/2"));
        mvc.perform(get("/books/2")).andExpect(content().string(containsString("1882")));
        // Без CSRF-токена навіть адміністратор отримує відмову
        mvc.perform(post("/books/delete").param("id", "3")).andExpect(status().isForbidden());
    }

    @Test
    void logsInAndOut() throws Exception {
        mvc.perform(formLogin().user("olena").password("olena123"))
                .andExpect(authenticated().withRoles("USER")).andExpect(redirectedUrl("/books"));
        mvc.perform(formLogin().user("olena").password("wrong")).andExpect(unauthenticated());
        mvc.perform(logout()).andExpect(redirectedUrl("/login?logout"));
    }

    @Test
    void registersUserWhoMustConfirmEmailFirst() throws Exception {
        mvc.perform(post("/register").with(csrf()).param("username", "reader").param("email", "reader@example.com")
                .param("password", "secret-123")).andExpect(redirectedUrl("/login?check"));
        var user = users.findByUsername("reader").orElseThrow();
        assertEquals("USER", user.getRole());
        assertTrue(user.getPassword().startsWith("$2a$"));

        mvc.perform(formLogin().user("reader").password("secret-123")).andExpect(unauthenticated());
        mvc.perform(get("/confirm").param("code", user.getConfirmationCode()))
                .andExpect(redirectedUrl("/login?confirmed"));
        mvc.perform(formLogin().user("reader").password("secret-123")).andExpect(authenticated().withRoles("USER"));
    }

    @Test
    void rejectsWeakPasswordAndTakenUsername() throws Exception {
        mvc.perform(post("/register").with(csrf()).param("username", "someone").param("email", "a@example.com")
                .param("password", "short")).andExpect(status().isOk());
        assertTrue(users.findByUsername("someone").isEmpty());
        mvc.perform(post("/register").with(csrf()).param("username", "olena").param("email", "b@example.com")
                .param("password", "secret-123")).andExpect(status().isOk());
    }
}
