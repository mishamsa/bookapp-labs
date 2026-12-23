package sumdu.edu.ua.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.nio.charset.StandardCharsets;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:controllers")
@AutoConfigureMockMvc
class ControllersTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void listsBooksAndReturnsBookWithComments() throws Exception {
        mvc.perform(get("/books").param("q", "франко"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].title").value("Захар Беркут"));
        mvc.perform(get("/books/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.book.title").value("Кобзар"))
                .andExpect(jsonPath("$.comments[0].createdAt").isString());
    }

    @Test
    void createsUpdatesAndDeletesBook() throws Exception {
        String location = mvc.perform(json(post("/books"), "{\"title\":\"Нова\",\"author\":\"Автор\",\"year\":2020}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8)
                .replaceAll(".*\"id\":(\\d+).*", "/books/$1");
        mvc.perform(json(put(location), "{\"title\":\"Інша\",\"author\":\"Автор\",\"year\":2021}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Інша"));
        mvc.perform(delete(location)).andExpect(status().isNoContent());
        mvc.perform(get(location)).andExpect(status().isNotFound());
    }

    @Test
    void addsComment() throws Exception {
        mvc.perform(json(post("/comments"), "{\"bookId\":2,\"author\":\"Олена\",\"text\":\"Гарна книга\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber());
    }

    @Test
    void mapsErrorsToStatusCodes() throws Exception {
        mvc.perform(get("/books/abc")).andExpect(status().isBadRequest());
        mvc.perform(get("/books/999")).andExpect(status().isNotFound());
        mvc.perform(get("/unknown")).andExpect(status().isNotFound());
        mvc.perform(delete("/books")).andExpect(status().isMethodNotAllowed());
        mvc.perform(delete("/books/1/comments/1")).andExpect(status().isConflict());
        mvc.perform(json(post("/books"), "{broken")).andExpect(status().isBadRequest());
        mvc.perform(json(post("/books"), "{\"title\":\"\",\"author\":\"A\",\"year\":1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("title is required"));
    }

    private static MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder request, String body) {
        return request.contentType(MediaType.APPLICATION_JSON).characterEncoding("UTF-8").content(body);
    }
}
