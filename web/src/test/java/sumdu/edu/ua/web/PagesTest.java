package sumdu.edu.ua.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Locale;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:pages")
@AutoConfigureMockMvc
@WithMockUser(username = "admin", roles = "ADMIN")
class PagesTest {

    private static final Locale UKRAINIAN = Locale.forLanguageTag("uk");

    @Autowired
    private MockMvc mvc;

    @Test
    void showsListInBrowserLanguage() throws Exception {
        mvc.perform(get("/books").locale(UKRAINIAN))
                .andExpect(view().name("books"))
                .andExpect(content().string(containsString("Каталог книг")));
        mvc.perform(get("/books").locale(Locale.ENGLISH))
                .andExpect(content().string(containsString("Book catalogue")));
    }

    @Test
    void showsMessageWhenNothingFound() throws Exception {
        mvc.perform(get("/books").param("q", "немає такої").locale(UKRAINIAN))
                .andExpect(content().string(containsString("Немає книг")))
                .andExpect(content().string(not(containsString("<table>"))));
    }

    @Test
    void addsBookThroughForm() throws Exception {
        mvc.perform(post("/books/add").with(csrf()).param("title", "Лісова пісня").param("author", "Леся Українка").param("year", "1911"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/books?sort=id,desc"));
        mvc.perform(get("/books").param("q", "лісова"))
                .andExpect(content().string(containsString("Леся Українка")));
    }

    @Test
    void returnsFormWithErrors() throws Exception {
        mvc.perform(post("/books/add").with(csrf()).param("title", "").param("author", "A").param("year", "2000"))
                .andExpect(view().name("book-form"))
                .andExpect(model().errorCount(1));
        mvc.perform(post("/books/add").with(csrf()).param("title", "T").param("author", "A").param("year", "abc").locale(UKRAINIAN))
                .andExpect(content().string(containsString("Рік має бути цілим числом")));
    }

    @Test
    void escapesUserText() throws Exception {
        mvc.perform(post("/comments").with(csrf()).param("bookId", "2").param("text", "<script>x</script>"))
                .andExpect(redirectedUrl("/books/2"));
        mvc.perform(get("/books/2"))
                .andExpect(content().string(not(containsString("<script>"))));
    }

    @Test
    void showsCommentsOfOneUser() throws Exception {
        mvc.perform(get("/users/2/comments").locale(UKRAINIAN))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Коментарі користувача: olena")));
        mvc.perform(get("/users/999/comments")).andExpect(status().isNotFound());
    }

    @Test
    void showsLocalizedErrorPage() throws Exception {
        mvc.perform(get("/books/999").locale(Locale.ENGLISH))
                .andExpect(status().isNotFound())
                .andExpect(content().string(containsString("Error 404")));
        mvc.perform(get("/unknown")).andExpect(status().isNotFound());
        mvc.perform(post("/comments/delete").with(csrf()).param("bookId", "1").param("commentId", "1"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void returnsToBookWithMessageWhenTextIsForbidden() throws Exception {
        mvc.perform(post("/comments").with(csrf()).param("bookId", "1").param("text", "Це СПАМ"))
                .andExpect(redirectedUrl("/books/1"))
                .andExpect(flash().attribute("commentError", "Коментар містить заборонене слово: спам"));
    }
}
