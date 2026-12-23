package sumdu.edu.ua.web.mail;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.web.config.AppProperties;

import java.time.LocalDateTime;
import java.time.Year;
import java.time.format.DateTimeFormatter;
import java.util.Map;

/** Формує HTML-листи й надсилає їх через SMTP. */
@Service
public class MailService {

    private static final Logger log = LoggerFactory.getLogger(MailService.class);
    private static final DateTimeFormatter ADDED = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final JavaMailSender mailSender;
    private final EmailTemplateProcessor templates;
    private final AppProperties.Mail settings;

    public MailService(JavaMailSender mailSender, EmailTemplateProcessor templates, AppProperties properties) {
        this.mailSender = mailSender;
        this.templates = templates;
        this.settings = properties.mail();
    }

    /** Повідомляє про нову книгу. Збій пошти не скасовує додавання книги, лише потрапляє в лог. */
    public void sendNewBookEmail(Book book) {
        if (settings.to().isBlank()) {
            log.info("Email skipped: app.mail.to is not set");
            return;
        }
        String html = templates.process("new_book.ftl", Map.of(
                "title", book.getTitle(),
                "author", book.getAuthor(),
                "year", book.getYear(),
                "added", LocalDateTime.now().format(ADDED),
                "logoUrl", settings.logoUrl(),
                "currentYear", Year.now().getValue()));
        send(settings.to(), "Нова книга в каталозі", html);
    }

    /** Надсилає посилання для підтвердження адреси нового користувача. */
    public void sendConfirmationEmail(String to, String username, String link) {
        String html = templates.process("confirm.ftl", Map.of("username", username, "link", link));
        send(to, "Підтвердження реєстрації", html);
    }

    private void send(String to, String subject, String html) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, "UTF-8");
            helper.setTo(to);
            helper.setFrom(settings.from());
            helper.setSubject(subject);
            helper.setText(html, true);
            mailSender.send(message);
            log.info("Email sent: subject={}", subject);
        } catch (MailException | MessagingException e) {
            log.error("Email failed: {}", e.getMessage());
        }
    }
}
