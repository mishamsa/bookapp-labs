package sumdu.edu.ua.web.mail;

import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.MailAuthenticationException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {"spring.datasource.url=jdbc:h2:mem:mail", "app.mail.to=reader@example.com"})
@AutoConfigureMockMvc
@WithMockUser(username = "admin", roles = "ADMIN")
class NewBookEmailTest {

    @Autowired
    private MockMvc mvc;
    @MockBean
    private JavaMailSender mailSender;

    @BeforeEach
    void createMessages() {
        when(mailSender.createMimeMessage()).thenAnswer(i -> new MimeMessage((Session) null));
    }

    @Test
    void sendsEmailAfterBookIsAdded() throws Exception {
        addBook();
        ArgumentCaptor<MimeMessage> sent = ArgumentCaptor.forClass(MimeMessage.class);
        verify(mailSender).send(sent.capture());
        assertEquals("Нова книга в каталозі", sent.getValue().getSubject());
        assertEquals("reader@example.com", sent.getValue().getAllRecipients()[0].toString());
    }

    @Test
    void keepsBookWhenMailServerRejectsPassword() throws Exception {
        doThrow(new MailAuthenticationException("bad credentials")).when(mailSender).send(any(MimeMessage.class));
        addBook();
    }

    private void addBook() throws Exception {
        mvc.perform(post("/books/add").with(csrf()).param("title", "Нова").param("author", "Автор").param("year", "2020"))
                .andExpect(status().is3xxRedirection());
    }
}
